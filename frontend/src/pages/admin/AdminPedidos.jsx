import { useState, useEffect } from 'react';
import { listarTodosPedidos, atualizarEstadoPedido, cancelarPedidoAdmin } from '../../api/pedidosApi';

const estadoCores = {
  PENDENTE:   'bg-yellow-50 text-yellow-700',
  CONFIRMADO: 'bg-blue-50 text-blue-700',
  ENVIADO:    'bg-purple-50 text-purple-700',
  ENTREGUE:   'bg-green-50 text-green-700',
  CANCELADO:  'bg-red-50 text-red-600',
};

const proximoEstado = { PENDENTE: 'CONFIRMADO', CONFIRMADO: 'ENVIADO', ENVIADO: 'ENTREGUE' };
const proximoLabel = { PENDENTE: '✅ Confirmar', CONFIRMADO: '🚚 Enviado', ENVIADO: '📦 Entregue' };

export default function AdminPedidos() {
  const [pedidos, setPedidos] = useState([]);
  const [filtroEstado, setFiltroEstado] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => { carregar(); }, [filtroEstado]);

  async function carregar() {
    setLoading(true);
    try {
      const res = await listarTodosPedidos(filtroEstado || null);
      setPedidos(res.data);
    } finally {
      setLoading(false);
    }
  }

  async function handleAvancar(id, estado) {
    try {
      const res = await atualizarEstadoPedido(id, proximoEstado[estado]);
      setPedidos(prev => prev.map(p => p.id === id ? res.data : p));
    } catch (err) {
      alert(err.response?.data || 'Erro ao avançar estado.');
    }
  }

  async function handleCancelar(id) {
    if (!confirm('Cancelar este pedido?')) return;
    try {
      const res = await cancelarPedidoAdmin(id);
      setPedidos(prev => prev.map(p => p.id === id ? res.data : p));
    } catch (err) {
      alert(err.response?.data || 'Erro ao cancelar.');
    }
  }

  return (
    <div className="max-w-6xl mx-auto px-4 py-10">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Pedidos</h1>
          <p className="text-slate-500 text-sm mt-1">{pedidos.length} pedido(s)</p>
        </div>
        <select value={filtroEstado} onChange={e => setFiltroEstado(e.target.value)}
          className="border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
          <option value="">Todos os estados</option>
          <option value="PENDENTE">Pendente</option>
          <option value="CONFIRMADO">Confirmado</option>
          <option value="ENVIADO">Enviado</option>
          <option value="ENTREGUE">Entregue</option>
          <option value="CANCELADO">Cancelado</option>
        </select>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-40 text-slate-400 text-sm">A carregar...</div>
      ) : pedidos.length === 0 ? (
        <div className="bg-white rounded-2xl border border-slate-200 p-12 text-center">
          <p className="text-slate-400 text-sm">Nenhum pedido encontrado.</p>
        </div>
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-slate-50 border-b border-slate-100">
                <tr>
                  <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Pedido</th>
                  <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Data</th>
                  <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Itens</th>
                  <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Total</th>
                  <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Estado</th>
                  <th className="text-right text-xs font-semibold text-slate-500 px-5 py-3">Ações</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {pedidos.map(pedido => (
                  <tr key={pedido.id} className="hover:bg-slate-50 transition">
                    <td className="px-5 py-3 text-sm font-semibold text-slate-800">#{pedido.id}</td>
                    <td className="px-5 py-3 text-xs text-slate-500">
                      {new Date(pedido.dataCriacao).toLocaleDateString('pt-MZ')}
                    </td>
                    <td className="px-5 py-3 text-xs text-slate-500">{pedido.itens?.length || 0} item(s)</td>
                    <td className="px-5 py-3 text-sm font-semibold text-blue-600">
                      {Number(pedido.total).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                    </td>
                    <td className="px-5 py-3">
                      <span className={`text-xs font-medium px-2.5 py-1 rounded-full ${estadoCores[pedido.estado]}`}>
                        {pedido.estado}
                      </span>
                    </td>
                    <td className="px-5 py-3 text-right">
                      <div className="flex items-center justify-end gap-2">
                        {proximoEstado[pedido.estado] && (
                          <button onClick={() => handleAvancar(pedido.id, pedido.estado)}
                            className="text-xs bg-blue-600 text-white px-3 py-1.5 rounded-lg hover:bg-blue-700 transition font-medium">
                            {proximoLabel[pedido.estado]}
                          </button>
                        )}
                        {(pedido.estado === 'PENDENTE' || pedido.estado === 'CONFIRMADO') && (
                          <button onClick={() => handleCancelar(pedido.id)}
                            className="text-xs text-red-500 hover:underline font-medium">
                            Cancelar
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}