import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import Logo from '../common/Logo';

export default function Navbar() {
  const { utilizador, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/catalogo');
  }

  return (
    <nav className="bg-white border-b border-slate-200 sticky top-0 z-50 shadow-sm">
      <div className="max-w-6xl mx-auto px-4 py-3 flex items-center justify-between">
        <Link to="/catalogo">
          <Logo size="md" />
        </Link>

        <div className="flex items-center gap-5">
          <Link to="/catalogo" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">
            Catálogo
          </Link>

          {!utilizador ? (
            <>
              <Link to="/login" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">
                Entrar
              </Link>
              <Link to="/registo" className="text-sm bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition font-medium">
                Registar
              </Link>
            </>
          ) : utilizador.perfil === 'ADMIN' ? (
            <>
              <Link to="/admin" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">Dashboard</Link>
              <Link to="/admin/produtos" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">Produtos</Link>
              <Link to="/admin/pedidos" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">Pedidos</Link>
              <span className="text-sm text-slate-400">|</span>
              <span className="text-sm text-slate-600 font-medium">👤 {utilizador.nome.split(' ')[0]}</span>
              <button onClick={handleLogout} className="text-sm text-red-500 hover:text-red-700 transition font-medium">Sair</button>
            </>
          ) : (
            <>
              <Link to="/carrinho" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">🛒 Carrinho</Link>
              <Link to="/pedidos" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">Pedidos</Link>
              <Link to="/perfil" className="text-sm text-slate-600 hover:text-blue-600 transition font-medium">👤 {utilizador.nome.split(' ')[0]}</Link>
              <button onClick={handleLogout} className="text-sm text-red-500 hover:text-red-700 transition font-medium">Sair</button>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}