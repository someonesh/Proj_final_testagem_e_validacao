import api from './axiosConfig';

export const registar = (dados) => api.post('/auth/registar', dados);
export const login = (dados) => api.post('/auth/login', dados);
export const obterPerfil = () => api.get('/utilizadores/perfil');
export const editarPerfil = (dados) => api.put('/utilizadores/perfil', dados);