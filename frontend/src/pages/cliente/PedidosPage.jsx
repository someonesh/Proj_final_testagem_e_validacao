import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { listarPedidos, cancelarPedido } from '../../api/pedidosApi';

const estadoCores = {
  PENDENTE:   'bg-yellow-50 text-yellow-700 border-yellow-200',
  CONFIRMADO: 'bg-blue-50 text-blue-700 border-blue-200',
  ENVIADO:    'bg-purple-50 text-purple-700 border-purple-200',
  ENTREGUE:   'bg-green-50 text-green-700 border-green-200',
  CANCELADO:  'bg-red-50 text-red-600 border-red-200',
};

const estadoLabel = {
  PENDENTE: '⏳ Pendente',
  CONFIRMADO: '✅ Confirmado',
  ENVIADO: '🚚 Enviado',
  ENTREGUE: '📦 Entregue',
  CANCELADO: '❌ Cancelado',
};

export default function PedidosPage() {
  const [pedidos, setPedidos] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    listarPedidos()
      .then(r => setPedidos(r.data))
      .finally(() => setLoading(false));
  }, []);

  async function handleCancelar(id) {
    if (!confirm('Tens a certeza que queres cancelar este pedido?')) return;
    try {
      const res = await cancelarPedido(id);
      setPedidos(prev => prev.map(p => p.id === id ? res.data : p));
    } catch (err) {
      alert(err.response?.data || 'Erro ao cancelar pedido.');
    }
  }

  if (loading) return <div className="flex items-center justify-center h-64 text-slate-400 text-sm">A carregar...</div>;

  return (
    <div className="max-w-3xl mx-auto px-4 py-10">
      <h1 className="text-2xl font-bold text-slate-800 mb-6">Os meus pedidos</h1>

      {pedidos.length === 0 ? (
        <div className="bg-white rounded-2xl border border-slate-200 p-16 flex flex-col items-center text-center">
          <div className="text-5xl mb-4">📋</div>
          <h2 className="text-lg font-semibold text-slate-700 mb-2">Nenhum pedido ainda</h2>
          <p className="text-slate-400 text-sm mb-6">Os teus pedidos aparecerão aqui após a compra.</p>
          <button onClick={() => navigate('/catalogo')} className="bg-blue-600 text-white text-sm font-semibold px-6 py-2.5 rounded-xl hover:bg-blue-700 transition">
            Comprar agora
          </button>
        </div>
      ) : (
        <div className="space-y-4">
          {pedidos.map(pedido => (
            <div key={pedido.id} className="bg-white rounded-2xl border border-slate-200 shadow-sm p-5">
              <div className="flex items-start justify-between mb-3">
                <div>
                  <p className="font-semibold text-slate-800 text-sm">Pedido #{pedido.id}</p>
                  <p className="text-xs text-slate-400 mt-0.5">
                    {new Date(pedido.dataCriacao).toLocaleDateString('pt-MZ', { day: '2-digit', month: 'long', year: 'numeric' })}
                  </p>
                </div>
                <span className={`text-xs font-medium px-2.5 py-1 rounded-full border ${estadoCores[pedido.estado]}`}>
                  {estadoLabel[pedido.estado]}
                </span>
              </div>

              <div className="border-t border-slate-100 pt-3 mb-3">
                {pedido.itens?.slice(0, 2).map(item => (
                  <div key={item.id} className="flex justify-between text-xs text-slate-500 py-0.5">
                    <span>{item.produtoNome} ×{item.quantidade}</span>
                    <span>{Number(item.subtotal).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}</span>
                  </div>
                ))}
                {pedido.itens?.length > 2 && (
                  <p className="text-xs text-slate-400 mt-1">+{pedido.itens.length - 2} mais item(s)</p>
                )}
              </div>

              <div className="flex items-center justify-between">
                <p className="font-bold text-blue-600">
                  {Number(pedido.total).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                </p>
                <div className="flex gap-2">
                  <button
                    onClick={() => navigate(`/pedidos/${pedido.id}`)}
                    className="text-xs text-blue-600 hover:underline font-medium"
                  >
                    Ver detalhe
                  </button>
                  {pedido.estado === 'PENDENTE' && (
                    <button
                      onClick={() => handleCancelar(pedido.id)}
                      className="text-xs text-red-500 hover:underline font-medium"
                    >
                      Cancelar
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}