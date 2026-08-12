import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const sair = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="topbar">
      <div className="topbar__inner">
        <Link to="/" className="brand">
          <span className="brand__mark">🎟</span>
          <span className="brand__text">
            ingresso<strong>SP</strong>
          </span>
        </Link>

        <nav className="topbar__nav">
          <NavLink to="/" end className={({ isActive }) => (isActive ? 'active' : '')}>
            Eventos
          </NavLink>
          {user?.papel === 'CUSTOMER' && (
            <NavLink to="/tickets" className={({ isActive }) => (isActive ? 'active' : '')}>
              Meus ingressos
            </NavLink>
          )}
          {user?.papel === 'ORGANIZER' && (
            <NavLink to="/organizer" className={({ isActive }) => (isActive ? 'active' : '')}>
              Painel do organizador
            </NavLink>
          )}
          {user?.papel === 'GATE' && (
            <NavLink to="/gate" className={({ isActive }) => (isActive ? 'active' : '')}>
              Portaria
            </NavLink>
          )}
        </nav>

        <div className="topbar__auth">
          {user ? (
            <>
              <span className="user-chip">
                {user.nome.split(' ')[0]} <em>{user.papel}</em>
              </span>
              <button className="btn btn--ghost" onClick={sair}>
                Sair
              </button>
            </>
          ) : (
            <>
              <Link className="btn btn--ghost" to="/login">
                Entrar
              </Link>
              <Link className="btn btn--primary" to="/register">
                Criar conta
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
