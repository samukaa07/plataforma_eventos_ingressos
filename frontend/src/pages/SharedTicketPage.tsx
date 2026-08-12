import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { QRCodeSVG } from 'qrcode.react';
import { IngressosApi } from '../api/endpoints';
import type { RespostaDeIngressoCompartilhado } from '../types';
import { extractErrorMessage } from '../api/client';

const formatadorDeData = new Intl.DateTimeFormat('pt-BR', {
  weekday: 'long',
  day: '2-digit',
  month: 'long',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

export default function SharedTicketPage() {
  const { codigo } = useParams<{ codigo: string }>();
  const [ingresso, setIngresso] = useState<RespostaDeIngressoCompartilhado | null>(null);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => {
    if (!codigo) return;
    IngressosApi.compartilhado(codigo)
      .then(setIngresso)
      .catch((err) => setErro(extractErrorMessage(err)));
  }, [codigo]);

  if (erro) return <div className="page"><div className="alert alert--error">{erro}</div></div>;
  if (!ingresso) return <div className="page"><p className="muted">Carregando ingresso…</p></div>;

  return (
    <div className="page share-page">
      <div className="ticket-stub ticket-stub--share">
        <div className="ticket-stub__main">
          <p className="muted small">Ingresso compartilhado</p>
          <h1>{ingresso.tituloEvento}</h1>
          <p>{formatadorDeData.format(new Date(ingresso.dataHoraEvento))}</p>
          <p>{ingresso.localEvento}</p>
          <span className={`badge ${ingresso.status === 'VALID' ? 'badge--ok' : 'badge--off'}`}>
            {ingresso.status === 'VALID' ? 'Válido' : ingresso.status}
          </span>
        </div>
        <div className="ticket-stub__perforation" />
        <div className="ticket-stub__qr">
          <QRCodeSVG value={window.location.href} size={140} bgColor="#fff8ec" fgColor="#171717" />
          <code className="ticket-code">{ingresso.codigoSeguro.slice(0, 12).toUpperCase()}</code>
        </div>
      </div>
      <p className="muted small share-note">
        Este link mostra apenas informações públicas do ingresso, sem dados do titular. A validação real
        acontece na portaria do evento.
      </p>
    </div>
  );
}
