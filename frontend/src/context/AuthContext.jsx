import { createContext, useContext, useState } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [utilizador, setUtilizador] = useState(() => {
    const saved = localStorage.getItem('utilizador');
    return saved ? JSON.parse(saved) : null;
  });

  function login(dados) {
    localStorage.setItem('token', dados.token);
    localStorage.setItem('utilizador', JSON.stringify({
      nome: dados.nome,
      perfil: dados.perfil,
    }));
    setUtilizador({ nome: dados.nome, perfil: dados.perfil });
  }

  function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('utilizador');
    setUtilizador(null);
  }

  return (
    <AuthContext.Provider value={{ utilizador, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}