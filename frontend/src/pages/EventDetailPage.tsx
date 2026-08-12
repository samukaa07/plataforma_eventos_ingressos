 import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { EventosApi, ReservasApi } from '../api/endpoints';
import type { RespostaDeEvento } from '../types';
import { extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';

const formatadorDeData = new Intl.DateTimeFormat('pt-BR', {
  weekday: 'long',
  day: '2-digit',
  month: 'long',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

const formatadorDeMoeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

export default function EventDetailPage() {
  const { id } = useParams<{ id: string }>();
  const [evento, setEvento] = useState<RespostaDeEvento | null>(null);
  const [quantidade, setQuantidade] = useState(1);
  const [carregando, setCarregando] = useState(true);
  const [reservando, setReservando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    if (!id) return;
    setCarregando(true);
    EventosApi.detalhar(id)
      .then(setEvento)
      .catch((err) => setErro(extractErrorMessage(err)))
      .finally(() => setCarregando(false));
  }, [id]);

  const reservar = async () => {
    if (!evento) return;
    if (!user) {
      navigate('/login', { state: { from: `/events/${evento.id}` } });
      return;
    }
    if (user.papel !== 'CUSTOMER') {
      setErro('Somente contas de cliente podem reservar ingressos.');
      return;
    }
    setErro(null);
    setReservando(true);
    try {
      const reserva = await ReservasApi.criar(evento.id, quantidade);
      navigate(`/checkout/${reserva.id}`);
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setReservando(false);
    }
  };

  if (carregando) return <div className="page"><p className="muted">Carregando…</p></div>;
  if (!evento) return <div className="page"><div className="alert alert--error">{erro ?? 'Evento não encontrado.'}</div></div>;

  const maximo = Math.min(evento.ingressosDisponiveis, 10);

  return (
    <div className="page event-detail">
      <div
        className="event-detail__banner"
        style={evento.imagemUrl ? { backgroundImage: `url(${evento.imagemUrl})` } : undefined}
      />

      <div className="event-detail__grid">
        <div className="event-detail__info">
          <h1>{evento.titulo}</h1>
          <p className="event-detail__meta">📅 {formatadorDeData.format(new Date(evento.dataHora))}</p>
          <p className="event-detail__meta">📍 {evento.local}</p>
          <p className="event-detail__desc">{evento.descricao}</p>
        </div>

        <aside className="ticket-box">
          <p className="price price--big">{formatadorDeMoeda.format(evento.precoIngresso)}</p>
          <p className="muted small">por ingresso (pista)</p>

          {erro && <div className="alert alert--error">{erro}</div>}

          {evento.ingressosDisponiveis <= 0 ? (
            <div className="alert alert--warning">Ingressos esgotados para este evento.</div>
          ) : (
            <>
              <label>
                Quantidade
                <input
                  type="number"
                  min={1}
                  max={maximo}
                  value={quantidade}
                  onChange={(e) => setQuantidade(Math.max(1, Math.min(maximo, Number(e.target.value) || 1)))}
                />
              </label>
              <p className="muted small">{evento.ingressosDisponiveis} lugares restantes</p>
              <p className="total">Total: {formatadorDeMoeda.format(evento.precoIngresso * quantidade)}</p>
              <button className="btn btn--primary btn--block" onClick={reservar} disabled={reservando}>
                {reservando ? 'Reservando…' : 'Reservar agora'}
              </button>
            </>
          )}
        </aside>
      </div>
    </div>
  );
}
