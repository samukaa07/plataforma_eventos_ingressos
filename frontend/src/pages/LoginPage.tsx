import { useState, type FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { AuthApi } from '../api/endpoints';
import { extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState<string | null>(null);
  const [carregando, setCarregando] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const aoEnviar = async (e: FormEvent) => {
    e.preventDefault();
    setErro(null);
    setCarregando(true);
    try {
      const resposta = await AuthApi.login(email, senha);
      login(resposta.token, resposta.user);
      const destino = (location.state as { from?: string })?.from ?? '/';
      navigate(destino, { replace: true });
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setCarregando(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-card" onSubmit={aoEnviar}>
        <h1>Entrar</h1>
        <p className="muted">Acesse com seu e-mail e senha.</p>

        {erro && <div className="alert alert--error">{erro}</div>}

        <label>
          E-mail
          <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="voce@email.com" />
        </label>
        <label>
          Senha
          <input type="password" required value={senha} onChange={(e) => setSenha(e.target.value)} placeholder="••••••••" />
        </label>

        <button className="btn btn--primary btn--block" type="submit" disabled={carregando}>
          {carregando ? 'Entrando…' : 'Entrar'}
        </button>

        <p className="muted small">
          Ainda não tem conta? <Link to="/register">Cadastre-se como cliente</Link>
        </p>

        <details className="seed-hint">
          <summary>Contas de teste (seed)</summary>
          <ul>
            <li><strong>Organizador:</strong> organizer@desafio.local / Organizer123!</li>
            <li><strong>Cliente 1:</strong> cliente1@desafio.local / Cliente123!</li>
            <li><strong>Cliente 2:</strong> cliente2@desafio.local / Cliente123!</li>
            <li><strong>Portaria:</strong> gate@desafio.local / Gate123!</li>
          </ul>
        </details>
      </form>
    </div>
  );
}
