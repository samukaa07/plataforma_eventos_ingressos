import { useEffect, useState } from 'react';
import { QRCodeSVG } from 'qrcode.react';
import { IngressosApi } from '../api/endpoints';
import type { RespostaDeIngresso } from '../types';
import { extractErrorMessage } from '../api/client';

const formatadorDeData = new Intl.DateTimeFormat('pt-BR', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

const rotuloStatus: Record<string, { texto: string; classe: string }> = {
  VALID: { texto: 'Válido', classe: 'badge--ok' },
  USED: { texto: 'Utilizado', classe: 'badge--off' },
  CANCELLED: { texto: 'Cancelado', classe: 'badge--off' },
};

export default function MyTicketsPage() {
  const [ingressos, setIngressos] = useState<RespostaDeIngresso[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [copiado, setCopiado] = useState<string | null>(null);

  useEffect(() => {
    IngressosApi.meusIngressos()
      .then(setIngressos)
      .catch((err) => setErro(extractErrorMessage(err)))
      .finally(() => setCarregando(false));
  }, []);

  const copiarLink = async (codigo: string) => {
    const link = `${window.location.origin}/share/${codigo}`;
    try {
      await navigator.clipboard.writeText(link);
      setCopiado(codigo);
      setTimeout(() => setCopiado(null), 2000);
    } catch {
      window.prompt('Copie o link do ingresso:', link);
    }
  };

  return (
    <div className="page">
      <h1>Meus ingressos</h1>
      {carregando && <p className="muted">Carregando…</p>}
      {erro && <div className="alert alert--error">{erro}</div>}
      {!carregando && ingressos.length === 0 && !erro && (
        <p className="muted">Você ainda não tem ingressos. Reserve um evento para começar.</p>
      )}

      <div className="ticket-grid">
        {ingressos.map((ingresso) => {
          const status = rotuloStatus[ingresso.status] ?? { texto: ingresso.status, classe: 'badge--off' };
          const linkCompartilhamento = `${window.location.origin}/share/${ingresso.codigoSeguro}`;
          return (
            <div key={ingresso.id} className="ticket-stub">
              <div className="ticket-stub__main">
                <h3>{ingresso.tituloEvento}</h3>
                <p>{formatadorDeData.format(new Date(ingresso.dataHoraEvento))}</p>
                <p>{ingresso.localEvento}</p>
                <span className={`badge ${status.classe}`}>{status.texto}</span>
                {ingresso.usadoEm && (
                  <p className="muted small">Utilizado em {formatadorDeData.format(new Date(ingresso.usadoEm))}</p>
                )}
                <button className="btn btn--ghost btn--small" onClick={() => copiarLink(ingresso.codigoSeguro)}>
                  {copiado === ingresso.codigoSeguro ? 'Link copiado!' : '🔗 Compartilhar ingresso'}
                </button>
              </div>
              <div className="ticket-stub__perforation" />
              <div className="ticket-stub__qr">
                <QRCodeSVG value={linkCompartilhamento} size={120} bgColor="#fff8ec" fgColor="#171717" />
                <code className="ticket-code">{ingresso.codigoSeguro.slice(0, 12).toUpperCase()}</code>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
