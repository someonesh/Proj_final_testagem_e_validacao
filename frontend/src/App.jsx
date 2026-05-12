import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import RotaProtegida from './components/common/RotaProtegida';
import RotaAdmin from './components/common/RotaAdmin';
import Navbar from './components/layout/Navbar';

import CatalogoPage from './pages/publico/CatalogoPage';
import ProdutoDetalhe from './pages/publico/ProdutoDetalhe';
import LoginPage from './pages/publico/LoginPage';
import RegistoPage from './pages/publico/RegistoPage';

import CarrinhoPage from './pages/cliente/CarrinhoPage';
import PedidosPage from './pages/cliente/PedidosPage';
import PedidoDetalhe from './pages/cliente/PedidoDetalhe';
import PerfilPage from './pages/cliente/PerfilPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import AdminProdutos from './pages/admin/AdminProdutos';
import AdminProdutoForm from './pages/admin/AdminProdutoForm';
import AdminPedidos from './pages/admin/AdminPedidos';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div className="min-h-screen bg-slate-50">
          <Navbar />
          <Routes>
            <Route path="/" element={<Navigate to="/catalogo" />} />
            <Route path="/catalogo" element={<CatalogoPage />} />
            <Route path="/catalogo/:id" element={<ProdutoDetalhe />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/registo" element={<RegistoPage />} />

            <Route element={<RotaProtegida />}>
              <Route path="/carrinho" element={<CarrinhoPage />} />
              <Route path="/pedidos" element={<PedidosPage />} />
              <Route path="/pedidos/:id" element={<PedidoDetalhe />} />
              <Route path="/perfil" element={<PerfilPage />} />
            </Route>

            <Route element={<RotaAdmin />}>
              <Route path="/admin" element={<AdminDashboard />} />
              <Route path="/admin/produtos" element={<AdminProdutos />} />
              <Route path="/admin/produtos/novo" element={<AdminProdutoForm />} />
              <Route path="/admin/produtos/editar/:id" element={<AdminProdutoForm />} />
              <Route path="/admin/pedidos" element={<AdminPedidos />} />
            </Route>
          </Routes>
        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}