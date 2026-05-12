import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function RotaAdmin() {
  const { utilizador } = useAuth();
  return utilizador?.perfil === 'ADMIN' ? <Outlet /> : <Navigate to="/catalogo" />;
}