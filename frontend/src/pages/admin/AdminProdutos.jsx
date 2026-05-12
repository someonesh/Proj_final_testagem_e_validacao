import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { listarTodosProdutos, alterarEstadoProduto } from '../../api/produtosApi';

export default function AdminProdutos() {
  const [produtos, setProdutos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filtro, setFiltro] = useState('');

  useEffect(() => {
    listarTodosProdutos()
      .then(r => setProdutos(r.data))
      .finally(() => setLoading(false));
  }, []);

  async function handleEstado(id, ativo) {
    try {
      const res = await alterarEstadoProduto(id, !ativo);
      setProdutos(prev => prev.map(p => p.id === id ? res.data : p));
    } catch (err) {
      alert(err.response?.data || 'Erro ao alterar estado.');
    }
  }

  const produtosFiltrados = produtos.filter(p =>
    p.nome.toLowerCase().includes(filtro.toLowerCase())
  );

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <p className="text-slate-400 text-sm">A carregar produtos...</p>
    </div>
  );

  return (
    <div className="max-w-6xl mx-auto px-4 py-10">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-slate-800">Produtos</h1>
          <p className="text-slate-500 text-sm mt-1">{produtos.length} produto(s) no catálogo</p>
        </div>
        <Link
          to="/admin/produtos/novo"
          className="bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold px-5 py-2.5 rounded-xl transition"
        >
          Novo produto
        </Link>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="p-4 border-b border-slate-100">
          <input
            type="text" value={filtro} onChange={e => setFiltro(e.target.value)}
            placeholder="Pesquisar produto..."
            className="w-full max-w-sm border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-slate-50 border-b border-slate-100">
              <tr>
                <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Produto</th>
                <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Categoria</th>
                <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Preço (MZN)</th>
                <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Stock</th>
                <th className="text-left text-xs font-semibold text-slate-500 px-5 py-3">Estado</th>
                <th className="text-right text-xs font-semibold text-slate-500 px-5 py-3">Ações</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {produtosFiltrados.map(produto => (
                <tr key={produto.id} className="hover:bg-slate-50 transition">
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 rounded-lg bg-slate-100 flex-shrink-0 overflow-hidden">
                        {produto.imagemUrl ? (
                          <img src={produto.imagemUrl} alt={produto.nome} className="w-full h-full object-cover" />
                        ) : (
                          <div className="w-full h-full flex items-center justify-center">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#94A3B8" strokeWidth="1.5">
                              <rect x="2" y="3" width="20" height="14" rx="2"/>
                              <line x1="8" y1="21" x2="16" y2="21"/>
                              <line x1="12" y1="17" x2="12" y2="21"/>
                            </svg>
                          </div>
                        )}
                      </div>
                      <div>
                        <p className="text-sm font-medium text-slate-800">{produto.nome}</p>
                        <p className="text-xs text-slate-400 truncate max-w-xs">{produto.descricao}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-5 py-4">
                    <span className="text-xs text-slate-600 bg-slate-100 px-2 py-1 rounded-lg">
                      {produto.categoriaNome || '—'}
                    </span>
                  </td>
                  <td className="px-5 py-4 text-sm font-semibold text-slate-800">
                    {Number(produto.preco).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                  </td>
                  <td className="px-5 py-4">
                    <span className={`text-xs font-semibold ${
                      produto.stock > 5 ? 'text-green-600' :
                      produto.stock > 0 ? 'text-yellow-600' : 'text-red-600'
                    }`}>
                      {produto.stock} un.
                    </span>
                  </td>
                  <td className="px-5 py-4">
                    <span className={`text-xs font-medium px-2.5 py-1 rounded-lg border ${
                      produto.ativo
                        ? 'bg-green-50 text-green-700 border-green-200'
                        : 'bg-slate-100 text-slate-500 border-slate-200'
                    }`}>
                      {produto.ativo ? 'Ativo' : 'Inativo'}
                    </span>
                  </td>
                  <td className="px-5 py-4 text-right">
                    <div className="flex items-center justify-end gap-3">
                      <Link
                        to={`/admin/produtos/editar/${produto.id}`}
                        className="text-xs text-blue-600 hover:underline font-medium"
                      >
                        Editar
                      </Link>
                      <button
                        onClick={() => handleEstado(produto.id, produto.ativo)}
                        className={`text-xs font-medium hover:underline ${
                          produto.ativo ? 'text-red-500' : 'text-green-600'
                        }`}
                      >
                        {produto.ativo ? 'Desativar' : 'Ativar'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {produtosFiltrados.length === 0 && (
                <tr>
                  <td colSpan={6} className="text-center text-sm text-slate-400 py-12">
                    Nenhum produto encontrado.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}