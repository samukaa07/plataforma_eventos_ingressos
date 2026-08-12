import { useEffect, useState } from 'react';
import { CatalogoApi, OrganizadorApi } from '../api/endpoints';
import type { FilmeResumido, RespostaDeEvento } from '../types';
import { extractErrorMessage } from '../api/client';

const formatadorDeData = new Intl.DateTimeFormat('pt-BR', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});
const formatadorDeMoeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

interface FormularioEvento {
  id?: string;
  titulo: string;
  descricao: string;
  imagemUrl: string;
  idExterno: string;
  dataHora: string;
  local: string;
  capacidade: number;
  precoIngresso: number;
}

const formularioVazio: FormularioEvento = {
  titulo: '',
  descricao: '',
  imagemUrl: '',
  idExterno: '',
  dataHora: '',
  local: '',
  capacidade: 50,
  precoIngresso: 0,
};

function paraDatetimeLocal(iso: string) {
  const d = new Date(iso);
  const pad = (n: number) => n.toString().padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export default function OrganizerDashboardPage() {
  const [eventos, setEventos] = useState<RespostaDeEvento[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [sucesso, setSucesso] = useState<string | null>(null);

  const [mostrarForm, setMostrarForm] = useState(false);
  const [form, setForm] = useState<FormularioEvento>(formularioVazio);
  const [salvando, setSalvando] = useState(false);

  const [buscaFilme, setBuscaFilme] = useState('');
  const [filmes, setFilmes] = useState<FilmeResumido[]>([]);
  const [buscandoFilmes, setBuscandoFilmes] = useState(false);

  const carregarEventos = () => {
    setCarregando(true);
    OrganizadorApi.meusEventos({ size: 50 })
      .then((pagina) => setEventos(pagina.content))
      .catch((err) => setErro(extractErrorMessage(err)))
      .finally(() => setCarregando(false));
  };

  useEffect(() => {
    carregarEventos();
  }, []);

  const abrirNovo = () => {
    setForm(formularioVazio);
    setMostrarForm(true);
    setSucesso(null);
    setErro(null);
  };

  const abrirEdicao = (evento: RespostaDeEvento) => {
    setForm({
      id: evento.id,
      titulo: evento.titulo,
      descricao: evento.descricao ?? '',
      imagemUrl: evento.imagemUrl ?? '',
      idExterno: '',
      dataHora: paraDatetimeLocal(evento.dataHora),
      local: evento.local,
      capacidade: evento.capacidade,
      precoIngresso: evento.precoIngresso,
    });
    setMostrarForm(true);
    setSucesso(null);
    setErro(null);
  };

  const pesquisarFilmes = async () => {
    setBuscandoFilmes(true);
    setErro(null);
    try {
      const resultado = await CatalogoApi.pesquisarFilmes(buscaFilme);
      setFilmes(resultado);
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setBuscandoFilmes(false);
    }
  };

  const preencherComFilme = (filme: FilmeResumido) => {
    setForm((f) => ({
      ...f,
      titulo: filme.titulo,
      descricao: filme.sinopse,
      imagemUrl: filme.imagemUrl,
      idExterno: filme.id,
    }));
  };

  const salvar = async (e: React.FormEvent) => {
    e.preventDefault();
    setSalvando(true);
    setErro(null);
    try {
      const payload = {
        titulo: form.titulo,
        descricao: form.descricao,
        imagemUrl: form.imagemUrl,
        idExterno: form.idExterno || undefined,
        dataHora: form.dataHora,
        local: form.local,
        capacidade: Number(form.capacidade),
        precoIngresso: Number(form.precoIngresso),
      };
      if (form.id) {
        await OrganizadorApi.editar(form.id, payload);
        setSucesso('Evento atualizado com sucesso.');
      } else {
        await OrganizadorApi.criar(payload);
        setSucesso('Evento criado como rascunho. Publique-o para exibir aos clientes.');
      }
      setMostrarForm(false);
      carregarEventos();
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setSalvando(false);
    }
  };

  const publicar = async (id: string) => {
    setErro(null);
    try {
      await OrganizadorApi.publicar(id);
      setSucesso('Evento publicado! Já está visível para os clientes.');
      carregarEventos();
    } catch (err) {
      setErro(extractErrorMessage(err));
    }
  };

  const cancelar = async (id: string, titulo: string) => {
    if (!window.confirm(`Tem certeza que deseja cancelar o evento "${titulo}"?\n\nEsta ação irá:\n- Invalidar todos os ingressos emitidos\n- Cancelar reservas pendentes\n- Tornar o evento indisponível\n\nEsta ação não pode ser desfeita.`)) {
      return;
    }
    setErro(null);
    try {
      await OrganizadorApi.cancelar(id);
      setSucesso('Evento cancelado com sucesso. Ingressos e reservas foram invalidados.');
      carregarEventos();
    } catch (err) {
      setErro(extractErrorMessage(err));
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Painel do organizador</h1>
        <button className="btn btn--primary" onClick={abrirNovo}>
          + Novo evento
        </button>
      </div>

      {sucesso && <div className="alert alert--success">{sucesso}</div>}
      {erro && <div className="alert alert--error">{erro}</div>}

      {mostrarForm && (
        <div className="organizer-form-card">
          <h2>{form.id ? 'Editar evento' : 'Novo evento'}</h2>

          {!form.id && (
            <div className="catalog-search">
              <h3>Buscar no catálogo (TMDb)</h3>
              <div className="search-bar">
                <input
                  value={buscaFilme}
                  onChange={(e) => setBuscaFilme(e.target.value)}
                  placeholder="Nome do filme…"
                />
                <button type="button" className="btn btn--ghost" onClick={pesquisarFilmes} disabled={buscandoFilmes}>
                  {buscandoFilmes ? 'Buscando…' : 'Buscar'}
                </button>
              </div>
              {filmes.length > 0 && (
                <div className="catalog-results">
                  {filmes.slice(0, 8).map((filme) => (
                    <button
                      type="button"
                      key={filme.id}
                      className="catalog-result"
                      onClick={() => preencherComFilme(filme)}
                    >
                      {filme.imagemUrl && <img src={filme.imagemUrl} alt={filme.titulo} />}
                      <span>{filme.titulo}</span>
                    </button>
                  ))}
                </div>
              )}
              <p className="muted small">
                Selecionar um filme preenche título, sinopse e imagem automaticamente. Ajuste data, local,
                capacidade e preço abaixo.
              </p>
            </div>
          )}

          <form onSubmit={salvar} className="organizer-form">
            <label>
              Título
              <input required value={form.titulo} onChange={(e) => setForm({ ...form, titulo: e.target.value })} />
            </label>
            <label>
              Descrição
              <textarea value={form.descricao} onChange={(e) => setForm({ ...form, descricao: e.target.value })} />
            </label>
            <label>
              Imagem (URL)
              <input value={form.imagemUrl} onChange={(e) => setForm({ ...form, imagemUrl: e.target.value })} />
            </label>
            <div className="form-row">
              <label>
                Data e hora
                <input
                  type="datetime-local"
                  required
                  value={form.dataHora}
                  onChange={(e) => setForm({ ...form, dataHora: e.target.value })}
                />
              </label>
              <label>
                Local
                <input required value={form.local} onChange={(e) => setForm({ ...form, local: e.target.value })} />
              </label>
            </div>
            <div className="form-row">
              <label>
                Capacidade
                <input
                  type="number"
                  min={1}
                  required
                  value={form.capacidade}
                  onChange={(e) => setForm({ ...form, capacidade: Number(e.target.value) })}
                />
              </label>
              <label>
                Preço do ingresso (R$)
                <input
                  type="number"
                  min={0}
                  step="0.01"
                  required
                  value={form.precoIngresso}
                  onChange={(e) => setForm({ ...form, precoIngresso: Number(e.target.value) })}
                />
              </label>
            </div>

            <div className="form-actions">
              <button className="btn btn--primary" type="submit" disabled={salvando}>
                {salvando ? 'Salvando…' : 'Salvar'}
              </button>
              <button className="btn btn--ghost" type="button" onClick={() => setMostrarForm(false)}>
                Cancelar
              </button>
            </div>
          </form>
        </div>
      )}

      <h2 className="section-title">Meus eventos</h2>
      {carregando && <p className="muted">Carregando…</p>}
      <div className="organizer-list">
        {eventos.map((evento) => (
          <div key={evento.id} className="organizer-row">
            <div>
              <strong>{evento.titulo}</strong>
              <p className="muted small">
                {formatadorDeData.format(new Date(evento.dataHora))} · {evento.local}
              </p>
              <p className="muted small">
                {formatadorDeMoeda.format(evento.precoIngresso)} · {evento.ingressosDisponiveis}/{evento.capacidade}{' '}
                disponíveis
              </p>
            </div>
            <div className="organizer-row__actions">
              <span className={`badge ${evento.status === 'PUBLISHED' ? 'badge--ok' : evento.status === 'CANCELLED' ? 'badge--off' : 'badge--draft'}`}>
                {evento.status === 'PUBLISHED' && 'Publicado'}
                {evento.status === 'DRAFT' && 'Rascunho'}
                {evento.status === 'CANCELLED' && 'Cancelado'}
                {evento.status === 'FINISHED' && 'Finalizado'}
              </span>
              {evento.status !== 'CANCELLED' && evento.status !== 'FINISHED' && (
                <>
                  <button className="btn btn--ghost btn--small" onClick={() => abrirEdicao(evento)}>
                    Editar
                  </button>
                  {evento.status !== 'PUBLISHED' && (
                    <button className="btn btn--primary btn--small" onClick={() => publicar(evento.id)}>
                      Publicar
                    </button>
                  )}
                  <button
                    className="btn btn--danger btn--small"
                    onClick={() => cancelar(evento.id, evento.titulo)}
                    title="Cancelar evento"
                  >
                    Cancelar
                  </button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
