import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { obterCarrinho, alterarQuantidade, removerItem } from '../../api/carrinhoApi';
import { finalizarPedido } from '../../api/pedidosApi';

export default function CarrinhoPage() {
  const [carrinho, setCarrinho] = useState(null);
  const [loading, setLoading] = useState(true);
  const [finalizando, setFinalizando] = useState(false);
  const [mensagem, setMensagem] = useState('');
  const navigate = useNavigate();

  useEffect(() => { carregar(); }, []);

  async function carregar() {
    try {
      const res = await obterCarrinho();
      setCarrinho(res.data);
    } finally {
      setLoading(false);
    }
  }

  async function handleQuantidade(itemId, quantidade) {
    const res = await alterarQuantidade(itemId, quantidade);
    setCarrinho(res.data);
  }

  async function handleRemover(itemId) {
    const res = await removerItem(itemId);
    setCarrinho(res.data);
  }

  async function handleFinalizar() {
    setFinalizando(true);
    try {
      await finalizarPedido();
      navigate('/pedidos');
    } catch (err) {
      setMensagem(err.response?.data || 'Erro ao finalizar pedido.');
      setTimeout(() => setMensagem(''), 4000);
    } finally {
      setFinalizando(false);
    }
  }

  if (loading) return <div className="flex items-center justify-center h-64 text-slate-400 text-sm">A carregar...</div>;

  const itens = carrinho?.itens || [];
  const total = carrinho?.total || 0;

  return (
    <div className="max-w-4xl mx-auto px-4 py-10">
      <h1 className="text-2xl font-bold text-slate-800 mb-6">O meu carrinho</h1>

      {mensagem && (
        <div className="bg-red-50 border border-red-200 text-red-600 rounded-xl px-4 py-3 mb-5 text-sm">⚠️ {mensagem}</div>
      )}

      {itens.length === 0 ? (
        <div className="bg-white rounded-2xl border border-slate-200 p-16 flex flex-col items-center text-center">
          <div className="text-5xl mb-4">🛒</div>
          <h2 className="text-lg font-semibold text-slate-700 mb-2">O teu carrinho está vazio</h2>
          <p className="text-slate-400 text-sm mb-6">Adiciona produtos do catálogo para começar.</p>
          <button onClick={() => navigate('/catalogo')} className="bg-blue-600 text-white text-sm font-semibold px-6 py-2.5 rounded-xl hover:bg-blue-700 transition">
            Ver catálogo
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* itens */}
          <div className="md:col-span-2 space-y-3">
            {itens.map(item => (
              <div key={item.id} className="bg-white rounded-2xl border border-slate-200 p-4 flex items-center gap-4">
                <div className="bg-slate-100 rounded-xl w-16 h-16 flex items-center justify-center text-2xl flex-shrink-0">🖥️</div>
                <div className="flex-1 min-w-0">
                  <h3 className="font-semibold text-slate-800 text-sm truncate">{item.produtoNome}</h3>
                  <p className="text-blue-600 text-sm font-medium mt-0.5">
                    {Number(item.precoUnitario).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                  </p>
                </div>
                <div className="flex items-center border border-slate-200 rounded-lg overflow-hidden">
                  <button onClick={() => item.quantidade > 1 ? handleQuantidade(item.id, item.quantidade - 1) : handleRemover(item.id)}
                    className="px-2.5 py-1.5 text-slate-600 hover:bg-slate-50 transition text-sm">−</button>
                  <span className="px-3 py-1.5 text-sm font-medium">{item.quantidade}</span>
                  <button onClick={() => handleQuantidade(item.id, item.quantidade + 1)}
                    className="px-2.5 py-1.5 text-slate-600 hover:bg-slate-50 transition text-sm">+</button>
                </div>
                <p className="text-slate-700 font-semibold text-sm w-28 text-right">
                  {Number(item.subtotal).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
                </p>
                <button onClick={() => handleRemover(item.id)} className="text-red-400 hover:text-red-600 transition text-lg ml-1">×</button>
              </div>
            ))}
          </div>

          {/* resumo */}
          <div className="bg-white rounded-2xl border border-slate-200 p-6 h-fit sticky top-20">
            <h2 className="font-semibold text-slate-800 mb-4">Resumo</h2>
            <div className="space-y-2 mb-4">
              {itens.map(item => (
                <div key={item.id} className="flex justify-between text-xs text-slate-500">
                  <span className="truncate mr-2">{item.produtoNome} ×{item.quantidade}</span>
                  <span className="flex-shrink-0">{Number(item.subtotal).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}</span>
                </div>
              ))}
            </div>
            <div className="border-t border-slate-100 pt-3 mb-5">
              <div className="flex justify-between font-bold text-slate-800">
                <span>Total</span>
                <span className="text-blue-600">{Number(total).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}</span>
              </div>
            </div>
            <button
              onClick={handleFinalizar}
              disabled={finalizando}
              className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-xl transition disabled:opacity-50 text-sm"
            >
              {finalizando ? 'A finalizar...' : 'Finalizar pedido'}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}