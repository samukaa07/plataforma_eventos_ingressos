import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ReservasApi } from '../api/endpoints';
import type { RespostaDeReserva } from '../types';
import { extractErrorMessage } from '../api/client';

const formatadorDeMoeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

function useCountdown(target: string | null) {
  const [restanteMs, setRestanteMs] = useState<number>(0);

  useEffect(() => {
    if (!target) return;
    const tick = () => setRestanteMs(new Date(target).getTime() - Date.now());
    tick();
    const id = setInterval(tick, 1000);
    return () => clearInterval(id);
  }, [target]);

  return restanteMs;
}

export default function CheckoutPage() {
  const { id } = useParams<{ id: string }>();
  const [reserva, setReserva] = useState<RespostaDeReserva | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [processando, setProcessando] = useState(false);
  const [resultado, setResultado] = useState<'CONFIRMED' | 'PAYMENT_FAILED' | null>(null);
  const navigate = useNavigate();

  const carregar = useCallback(() => {
    if (!id) return;
    ReservasApi.buscar(id).then(setReserva).catch((err) => setErro(extractErrorMessage(err)));
  }, [id]);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const restanteMs = useCountdown(reserva?.status === 'PENDING' ? reserva.expiraEm : null);
  const expirada = reserva?.status === 'PENDING' && restanteMs <= 0;

  const pagar = async (approved: boolean) => {
    if (!id) return;
    setErro(null);
    setProcessando(true);
    try {
      const resposta = await ReservasApi.pagar(id, approved);
      setResultado(resposta.status as 'CONFIRMED' | 'PAYMENT_FAILED');
      carregar();
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setProcessando(false);
    }
  };

  if (!reserva) {
    return <div className="page"><div className="alert alert--error">{erro ?? 'Carregando reserva…'}</div></div>;
  }

  const minutos = Math.max(0, Math.floor(restanteMs / 60000));
  const segundos = Math.max(0, Math.floor((restanteMs % 60000) / 1000));

  return (
    <div className="page checkout-page">
      <h1>Pagamento simulado</h1>
      <div className="checkout-card">
        <h2>{reserva.tituloEvento}</h2>
        <p>{reserva.quantidade} ingresso(s)</p>
        <p className="total">Total: {formatadorDeMoeda.format(reserva.valorTotal)}</p>

        {erro && <div className="alert alert--error">{erro}</div>}

        {resultado === 'CONFIRMED' && (
          <div className="alert alert--success">
            Pagamento aprovado! Seus ingressos já estão disponíveis.
            <button className="btn btn--primary btn--block" onClick={() => navigate('/tickets')}>
              Ver meus ingressos
            </button>
          </div>
        )}

        {resultado === 'PAYMENT_FAILED' && (
          <div className="alert alert--warning">
            Pagamento recusado. O estoque foi devolvido, você pode tentar novamente ou voltar aos eventos.
            <button className="btn btn--ghost btn--block" onClick={() => navigate('/')}>
              Voltar aos eventos
            </button>
          </div>
        )}

        {resultado === null && reserva.status === 'PENDING' && !expirada && (
          <>
            <p className="countdown">
              Expira em <strong>{minutos}m {segundos.toString().padStart(2, '0')}s</strong>
            </p>
            <p className="muted small">
              Este é um checkout simulado. Escolha um dos botões abaixo para representar uma aprovação ou
              recusa do provedor de pagamento.
            </p>
            <div className="checkout-actions">
              <button className="btn btn--primary" onClick={() => pagar(true)} disabled={processando}>
                {processando ? 'Processando…' : '✅ Simular aprovação'}
              </button>
              <button className="btn btn--danger" onClick={() => pagar(false)} disabled={processando}>
                {processando ? 'Processando…' : '❌ Simular recusa'}
              </button>
            </div>
          </>
        )}

        {resultado === null && (expirada || reserva.status !== 'PENDING') && (
          <div className="alert alert--warning">
            Esta reserva não está mais disponível para pagamento (status atual: {reserva.status}).
            <button className="btn btn--ghost btn--block" onClick={() => navigate('/')}>
              Voltar aos eventos
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
