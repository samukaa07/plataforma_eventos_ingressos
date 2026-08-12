import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthApi } from '../api/endpoints';
import { extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState<string | null>(null);
  const [carregando, setCarregando] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const aoEnviar = async (e: FormEvent) => {
    e.preventDefault();
    setErro(null);
    setCarregando(true);
    try {
      const resposta = await AuthApi.register(nome, email, senha);
      login(resposta.token, resposta.user);
      navigate('/', { replace: true });
    } catch (err) {
      setErro(extractErrorMessage(err));
    } finally {
      setCarregando(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-card" onSubmit={aoEnviar}>
        <h1>Criar conta</h1>
        <p className="muted">
          O cadastro público cria uma conta de <strong>cliente</strong>. Contas de organizador e portaria são
          provisionadas pela equipe (veja o seed no README).
        </p>

        {erro && <div className="alert alert--error">{erro}</div>}

        <label>
          Nome
          <input required value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Seu nome completo" />
        </label>
        <label>
          E-mail
          <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="voce@email.com" />
        </label>
        <label>
          Senha
          <input
            type="password"
            required
            minLength={6}
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            placeholder="Mínimo 6 caracteres"
          />
        </label>

        <button className="btn btn--primary btn--block" type="submit" disabled={carregando}>
          {carregando ? 'Criando…' : 'Criar conta'}
        </button>

        <p className="muted small">
          Já tem conta? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </div>
  );
}
