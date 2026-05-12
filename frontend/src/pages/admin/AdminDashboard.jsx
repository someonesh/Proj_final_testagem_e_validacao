import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { listarTodosProdutos } from '../../api/produtosApi';
import { listarTodosPedidos } from '../../api/pedidosApi';

function StatCard({ label, value, sub }) {
  return (
    <div className="bg-white rounded-2xl border border-slate-200 p-5">
      <p className="text-xs text-slate-500 font-medium mb-1">{label}</p>
      <p className="text-2xl font-bold text-slate-800">{value}</p>
      {sub && <p className="text-xs text-slate-400 mt-0.5">{sub}</p>}
    </div>
  );
}

export default function AdminDashboard() {
  const [produtos, setProdutos] = useState([]);
  const [pedidos, setPedidos] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([listarTodosProdutos(), listarTodosPedidos()])
      .then(([p, ped]) => { setProdutos(p.data); setPedidos(ped.data); })
      .finally(() => setLoading(false));
  }, []);

  const pendentes = pedidos.filter(p => p.estado === 'PENDENTE').length;
  const confirmados = pedidos.filter(p => p.estado === 'CONFIRMADO').length;
  const totalVendas = pedidos
    .filter(p => p.estado !== 'CANCELADO')
    .reduce((acc, p) => acc + Number(p.total), 0);

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <p className="text-slate-400 text-sm">A carregar...</p>
    </div>
  );

  return (
    <div className="max-w-6xl mx-auto px-4 py-10">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-slate-800">Dashboard</h1>
        <p className="text-slate-500 text-sm mt-1">Visão geral da TecnoLoja</p>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        <StatCard label="Produtos" value={produtos.length} sub="no catálogo" />
        <StatCard label="Pendentes" value={pendentes} sub="aguardam confirmação" />
        <StatCard label="Confirmados" value={confirmados} sub="em processamento" />
        <StatCard
          label="Total vendas"
          value={totalVendas.toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
          sub="excluindo cancelados"
        />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-slate-200 p-5">
          <h2 className="font-semibold text-slate-800 mb-4 text-sm">Ações rápidas</h2>
          <div className="space-y-1">
            <Link to="/admin/produtos/novo" className="flex items-center justify-between p-3 rounded-xl hover:bg-slate-50 transition group">
              <span className="text-sm text-slate-700 group-hover:text-blue-600 transition">Criar novo produto</span>
              <span className="text-slate-300 group-hover:text-blue-400 transition text-xs">→</span>
            </Link>
            <Link to="/admin/produtos" className="flex items-center justify-between p-3 rounded-xl hover:bg-slate-50 transition group">
              <span className="text-sm text-slate-700 group-hover:text-blue-600 transition">Gerir produtos</span>
              <span className="text-slate-300 group-hover:text-blue-400 transition text-xs">→</span>
            </Link>
            <Link to="/admin/pedidos" className="flex items-center justify-between p-3 rounded-xl hover:bg-slate-50 transition group">
              <span className="text-sm text-slate-700 group-hover:text-blue-600 transition">Ver todos os pedidos</span>
              <span className="text-slate-300 group-hover:text-blue-400 transition text-xs">→</span>
            </Link>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-semibold text-slate-800 text-sm">Últimos pedidos</h2>
            <Link to="/admin/pedidos" className="text-xs text-blue-600 hover:underline">Ver todos</Link>
          </div>
          <div className="space-y-1">
            {pedidos.slice(0, 5).map(pedido => (
              <div key={pedido.id} className="flex items-center justify-between py-2.5 border-b border-slate-50 last:border-0">
                <div>
                  <p className="text-sm font-medium text-slate-700">Pedido #{pedido.id}</p>
                  <p className="text-xs text-slate-400">
                    {Number(pedido.total).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                  </p>
                </div>
                <span className={`text-xs font-medium px-2 py-0.5 rounded-lg border ${
                  pedido.estado === 'PENDENTE' ? 'bg-yellow-50 text-yellow-700 border-yellow-200' :
                  pedido.estado === 'CONFIRMADO' ? 'bg-blue-50 text-blue-700 border-blue-200' :
                  pedido.estado === 'ENVIADO' ? 'bg-purple-50 text-purple-700 border-purple-200' :
                  pedido.estado === 'ENTREGUE' ? 'bg-green-50 text-green-700 border-green-200' :
                  'bg-slate-100 text-slate-500 border-slate-200'
                }`}>
                  {pedido.estado}
                </span>
              </div>
            ))}
            {pedidos.length === 0 && (
              <p className="text-sm text-slate-400 text-center py-6">Nenhum pedido ainda.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}