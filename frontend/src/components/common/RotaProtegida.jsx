import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function RotaProtegida() {
  const { utilizador } = useAuth();
  return utilizador ? <Outlet /> : <Navigate to="/login" />;
}