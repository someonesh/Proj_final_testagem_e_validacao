import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { obterProduto } from '../../api/produtosApi';
import { adicionarItem } from '../../api/carrinhoApi';
import { useAuth } from '../../context/AuthContext';

export default function ProdutoDetalhe() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { utilizador } = useAuth();
  const [produto, setProduto] = useState(null);
  const [quantidade, setQuantidade] = useState(1);
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [mensagem, setMensagem] = useState('');

  useEffect(() => {
    obterProduto(id)
      .then(r => setProduto(r.data))
      .catch(() => navigate('/catalogo'))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleAddCarrinho() {
    if (!utilizador) { navigate('/login'); return; }
    setAdding(true);
    try {
      await adicionarItem({ produtoId: produto.id, quantidade });
      setMensagem('Adicionado ao carrinho! 🛒');
      setTimeout(() => setMensagem(''), 3000);
    } catch (err) {
      setMensagem(err.response?.data || 'Erro ao adicionar.');
      setTimeout(() => setMensagem(''), 3000);
    } finally {
      setAdding(false);
    }
  }

  if (loading) return <div className="flex items-center justify-center h-64 text-slate-400 text-sm">A carregar...</div>;
  if (!produto) return null;

  return (
    <div className="max-w-4xl mx-auto px-4 py-10">
      <button onClick={() => navigate(-1)} className="text-sm text-slate-500 hover:text-blue-600 mb-6 flex items-center gap-1">
        ← Voltar ao catálogo
      </button>

      {mensagem && (
        <div className="fixed top-20 right-4 bg-slate-800 text-white text-sm px-5 py-3 rounded-xl shadow-lg z-50">
          {mensagem}
        </div>
      )}

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="grid grid-cols-1 md:grid-cols-2">
          {/* imagem */}
          <div className="bg-slate-100 flex items-center justify-center h-72 md:h-auto">
            {produto.imagemUrl ? (
              <img src={produto.imagemUrl} alt={produto.nome} className="h-full w-full object-cover" />
            ) : (
              <div className="text-8xl">🖥️</div>
            )}
          </div>

          {/* info */}
          <div className="p-8 flex flex-col justify-between">
            <div>
              {produto.categoriaNome && (
                <span className="text-xs font-medium text-blue-600 bg-blue-50 px-2 py-0.5 rounded-full">
                  {produto.categoriaNome}
                </span>
              )}
              <h1 className="text-2xl font-bold text-slate-800 mt-3 mb-2">{produto.nome}</h1>
              <p className="text-slate-500 text-sm leading-relaxed mb-4">{produto.descricao || 'Sem descrição disponível.'}</p>

              <div className="flex items-center gap-3 mb-2">
                <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${produto.stock > 0 ? 'bg-green-50 text-green-600' : 'bg-red-50 text-red-600'}`}>
                  {produto.stock > 0 ? `${produto.stock} em stock` : 'Sem stock'}
                </span>
              </div>

              <p className="text-3xl font-bold text-blue-600 mt-4">
                {Number(produto.preco).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
              </p>
            </div>

            {utilizador?.perfil !== 'ADMIN' && (
              <div className="mt-6 space-y-3">
                <div className="flex items-center gap-3">
                  <label className="text-sm text-slate-600 font-medium">Quantidade</label>
                  <div className="flex items-center border border-slate-200 rounded-lg overflow-hidden">
                    <button
                      onClick={() => setQuantidade(q => Math.max(1, q - 1))}
                      className="px-3 py-1.5 text-slate-600 hover:bg-slate-50 transition text-sm"
                    >−</button>
                    <span className="px-4 py-1.5 text-sm font-medium">{quantidade}</span>
                    <button
                      onClick={() => setQuantidade(q => Math.min(produto.stock, q + 1))}
                      className="px-3 py-1.5 text-slate-600 hover:bg-slate-50 transition text-sm"
                    >+</button>
                  </div>
                </div>
                <button
                  onClick={handleAddCarrinho}
                  disabled={adding || produto.stock === 0}
                  className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-xl transition disabled:opacity-50"
                >
                  {adding ? 'A adicionar...' : produto.stock === 0 ? 'Sem stock' : '🛒 Adicionar ao carrinho'}
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}