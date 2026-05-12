import api from './axiosConfig';

export const listarProdutos = (params) => api.get('/produtos', { params });
export const obterProduto = (id) => api.get(`/produtos/${id}`);
export const listarCategorias = () => api.get('/categorias');

// admin
export const listarTodosProdutos = () => api.get('/admin/produtos');
export const criarProduto = (dados) => api.post('/admin/produtos', dados);
export const editarProduto = (id, dados) => api.put(`/admin/produtos/${id}`, dados);
export const alterarEstadoProduto = (id, ativo) => api.patch(`/admin/produtos/${id}/estado`, { ativo });