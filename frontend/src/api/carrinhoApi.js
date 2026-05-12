import api from './axiosConfig';

export const obterCarrinho = () => api.get('/carrinho');
export const adicionarItem = (dados) => api.post('/carrinho/itens', dados);
export const alterarQuantidade = (itemId, quantidade) => api.put(`/carrinho/itens/${itemId}`, { quantidade });
export const removerItem = (itemId) => api.delete(`/carrinho/itens/${itemId}`);