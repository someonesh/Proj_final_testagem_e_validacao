import api from './axiosConfig';

export const finalizarPedido = () => api.post('/pedidos');
export const listarPedidos = () => api.get('/pedidos');
export const obterPedido = (id) => api.get(`/pedidos/${id}`);
export const cancelarPedido = (id) => api.delete(`/pedidos/${id}`);

// admin
export const listarTodosPedidos = (estado) => api.get('/admin/pedidos', { params: estado ? { estado } : {} });
export const atualizarEstadoPedido = (id, estado) => api.patch(`/admin/pedidos/${id}/estado`, { estado });
export const cancelarPedidoAdmin = (id) => api.delete(`/admin/pedidos/${id}`);