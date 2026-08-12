import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { EventosApi } from '../api/endpoints';
import type { RespostaDeEvento } from '../types';
import { extractErrorMessage } from '../api/client';

const formatadorDeData = new Intl.DateTimeFormat('pt-BR', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});

const formatadorDeMoeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

export default function EventsListPage() {
  const [busca, setBusca] = useState('');
  const [buscaAplicada, setBuscaAplicada] = useState('');
  const [eventos, setEventos] = useState<RespostaDeEvento[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => {
    let cancelado = false;
    setCarregando(true);
    setErro(null);
    EventosApi.listarPublicados({ busca: buscaAplicada || undefined, size: 24 })
      .then((pagina) => {
        if (!cancelado) setEventos(pagina.content);
      })
      .catch((err) => {
        if (!cancelado) setErro(extractErrorMessage(err));
      })
      .finally(() => {
        if (!cancelado) setCarregando(false);
      });
    return () => {
      cancelado = true;
    };
  }, [buscaAplicada]);

  return (
    <div className="page">
      <section className="hero">
        <h1>Encontre seu próximo evento</h1>
        <p>Shows e sessões de cinema com ingresso digital, QR seguro e validação na portaria.</p>
        <form
          className="search-bar"
          onSubmit={(e) => {
            e.preventDefault();
            setBuscaAplicada(busca.trim());
          }}
        >
          <input
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
            placeholder="Buscar por título ou local…"
            aria-label="Buscar eventos"
          />
          <button className="btn btn--primary" type="submit">
            Buscar
          </button>
        </form>
      </section>

      {erro && <div className="alert alert--error">{erro}</div>}
      {carregando && <p className="muted">Carregando eventos…</p>}

      {!carregando && eventos.length === 0 && !erro && (
        <p className="muted">Nenhum evento publicado encontrado{buscaAplicada ? ` para "${buscaAplicada}"` : ''}.</p>
      )}

      <div className="event-grid">
        {eventos.map((evento) => (
          <Link key={evento.id} to={`/events/${evento.id}`} className="event-card">
            <div
              className="event-card__poster"
              style={evento.imagemUrl ? { backgroundImage: `url(${evento.imagemUrl})` } : undefined}
            >
              {!evento.imagemUrl && <span>{evento.titulo.slice(0, 2).toUpperCase()}</span>}
            </div>
            <div className="event-card__body">
              <h3>{evento.titulo}</h3>
              <p className="event-card__meta">{formatadorDeData.format(new Date(evento.dataHora))}</p>
              <p className="event-card__meta">{evento.local}</p>
              <div className="event-card__footer">
                <span className="price">{formatadorDeMoeda.format(evento.precoIngresso)}</span>
                <span className={`badge ${evento.ingressosDisponiveis > 0 ? 'badge--ok' : 'badge--off'}`}>
                  {evento.ingressosDisponiveis > 0 ? `${evento.ingressosDisponiveis} disponíveis` : 'Esgotado'}
                </span>
              </div>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
}
