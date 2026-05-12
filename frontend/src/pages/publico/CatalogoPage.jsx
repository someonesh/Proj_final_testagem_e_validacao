import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { listarProdutos, listarCategorias } from '../../api/produtosApi';
import { adicionarItem } from '../../api/carrinhoApi';
import { useAuth } from '../../context/AuthContext';

function ProdutoCard({ produto, onAddCarrinho }) {
  const [adding, setAdding] = useState(false);
  const { utilizador } = useAuth();

  async function handleAdd() {
    setAdding(true);
    try { await onAddCarrinho(produto.id); }
    finally { setAdding(false); }
  }

  return (
    <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden hover:shadow-lg transition-all duration-200 flex flex-col">
      <div className="bg-slate-100 h-52 flex items-center justify-center overflow-hidden">
        {produto.imagemUrl ? (
          <img src={produto.imagemUrl} alt={produto.nome} className="h-full w-full object-cover" />
        ) : (
          <div className="flex flex-col items-center gap-2">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" strokeWidth="1.5">
              <rect x="2" y="3" width="20" height="14" rx="2"/>
              <line x1="8" y1="21" x2="16" y2="21"/>
              <line x1="12" y1="17" x2="12" y2="21"/>
            </svg>
            <span className="text-xs text-slate-400">Sem imagem</span>
          </div>
        )}
      </div>
      <div className="p-4 flex flex-col flex-1">
        {produto.categoriaNome && (
          <span className="text-xs font-medium text-blue-600 bg-blue-50 px-2 py-0.5 rounded-full w-fit mb-2">
            {produto.categoriaNome}
          </span>
        )}
        <h3 className="font-semibold text-slate-800 text-sm leading-snug mb-1 line-clamp-2">{produto.nome}</h3>
        {produto.descricao && (
          <p className="text-xs text-slate-400 line-clamp-2 mb-2">{produto.descricao}</p>
        )}
        <div className="mt-auto pt-3 border-t border-slate-100">
          <div className="flex items-center justify-between mb-3">
            <p className="text-blue-600 font-bold text-base">
              {Number(produto.preco).toLocaleString('pt-MZ', { style: 'currency', currency: 'MZN' })}
            </p>
            <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${
              produto.stock > 5 ? 'bg-green-50 text-green-600' :
              produto.stock > 0 ? 'bg-yellow-50 text-yellow-600' :
              'bg-red-50 text-red-600'
            }`}>
              {produto.stock > 0 ? `${produto.stock} un.` : 'Esgotado'}
            </span>
          </div>
          <div className="flex gap-2">
            <Link
              to={`/catalogo/${produto.id}`}
              className="flex-1 text-center border border-slate-200 text-slate-600 text-xs font-medium py-2 rounded-lg hover:border-blue-300 hover:text-blue-600 transition"
            >
              Ver detalhes
            </Link>
            {utilizador && utilizador.perfil !== 'ADMIN' && (
              <button
                onClick={handleAdd}
                disabled={adding || produto.stock === 0}
                className="flex-1 bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold py-2 rounded-lg transition disabled:opacity-50"
              >
                {adding ? '...' : produto.stock === 0 ? 'Esgotado' : '+ Carrinho'}
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default function CatalogoPage() {
  const [produtos, setProdutos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [filtros, setFiltros] = useState({ nome: '', categoriaId: '', precoMin: '', precoMax: '' });
  const [loading, setLoading] = useState(true);
  const [mensagem, setMensagem] = useState({ texto: '', tipo: '' });

  useEffect(() => {
    listarCategorias().then(r => setCategorias(r.data));
    carregarProdutos();
  }, []);

  async function carregarProdutos(params = {}) {
    setLoading(true);
    try {
      const res = await listarProdutos(params);
      setProdutos(res.data);
    } finally {
      setLoading(false);
    }
  }

  function handleFiltro(e) {
    setFiltros({ ...filtros, [e.target.name]: e.target.value });
  }

  function handlePesquisa(e) {
    e.preventDefault();
    const params = {};
    if (filtros.nome) params.nome = filtros.nome;
    if (filtros.categoriaId) params.categoriaId = filtros.categoriaId;
    if (filtros.precoMin) params.precoMin = filtros.precoMin;
    if (filtros.precoMax) params.precoMax = filtros.precoMax;
    carregarProdutos(params);
  }

  function limparFiltros() {
    setFiltros({ nome: '', categoriaId: '', precoMin: '', precoMax: '' });
    carregarProdutos();
  }

  async function handleAddCarrinho(produtoId) {
    try {
      await adicionarItem({ produtoId, quantidade: 1 });
      setMensagem({ texto: 'Produto adicionado ao carrinho!', tipo: 'sucesso' });
    } catch (err) {
      setMensagem({ texto: err.response?.data || 'Erro ao adicionar.', tipo: 'erro' });
    }
    setTimeout(() => setMensagem({ texto: '', tipo: '' }), 3000);
  }

  return (
    <div className="min-h-screen bg-slate-50">

      {/* HERO largura total */}
      <div className="w-full bg-slate-900 px-8 py-14">
        <p className="text-blue-400 text-sm font-medium mb-2 tracking-wide uppercase">TecnoLoja</p>
        <h1 className="text-4xl font-bold text-white mb-3">Tecnologia ao teu alcance</h1>
        <p className="text-slate-400 text-base max-w-xl">
          Os melhores portáteis, periféricos e soluções de armazenamento com entrega rápida.
        </p>
      </div>

      {/* toast */}
      {mensagem.texto && (
        <div className={`fixed top-20 right-4 text-white text-sm px-5 py-3 rounded-xl shadow-lg z-50 ${
          mensagem.tipo === 'sucesso' ? 'bg-green-600' : 'bg-red-500'
        }`}>
          {mensagem.tipo === 'sucesso' ? '✅' : '⚠️'} {mensagem.texto}
        </div>
      )}

      {/* FILTROS largura total */}
      <div className="w-full bg-white border-b border-slate-200 shadow-sm px-8 py-5">
        <form onSubmit={handlePesquisa} className="flex flex-wrap items-end gap-3">
          <div className="flex-1 min-w-48">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Pesquisar</label>
            <input
              type="text" name="nome" value={filtros.nome} onChange={handleFiltro}
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="Nome do produto..."
            />
          </div>
          <div className="min-w-40">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Categoria</label>
            <select
              name="categoriaId" value={filtros.categoriaId} onChange={handleFiltro}
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
            >
              <option value="">Todas</option>
              {categorias.map(c => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </div>
          <div className="min-w-32">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Preço mín. (MZN)</label>
            <input
              type="number" name="precoMin" value={filtros.precoMin} onChange={handleFiltro}
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="0"
            />
          </div>
          <div className="min-w-32">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Preço máx. (MZN)</label>
            <input
              type="number" name="precoMax" value={filtros.precoMax} onChange={handleFiltro}
              className="w-full border border-slate-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="999999"
            />
          </div>
          <div className="flex gap-2">
            <button type="submit" className="bg-blue-600 text-white text-sm font-semibold px-5 py-2.5 rounded-xl hover:bg-blue-700 transition">
              Pesquisar
            </button>
            <button type="button" onClick={limparFiltros} className="border border-slate-200 text-slate-500 text-sm px-4 py-2.5 rounded-xl hover:bg-slate-50 transition">
              Limpar
            </button>
          </div>
        </form>
      </div>

      {/* PRODUTOS largura total */}
      <div className="w-full px-8 py-8">
        <p className="text-sm text-slate-500 mb-5">
          {loading ? 'A carregar...' : `${produtos.length} produto(s) encontrado(s)`}
        </p>

        {loading ? (
          <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4">
            {[...Array(12)].map((_, i) => (
              <div key={i} className="bg-white rounded-2xl border border-slate-200 h-80 animate-pulse" />
            ))}
          </div>
        ) : produtos.length === 0 ? (
          <div className="bg-white rounded-2xl border border-slate-200 p-16 flex flex-col items-center text-center">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" strokeWidth="1.5" className="mb-4">
              <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
            <p className="text-slate-500 font-medium mb-1">Nenhum produto encontrado</p>
            <p className="text-slate-400 text-sm mb-4">Tenta ajustar os filtros.</p>
            <button onClick={limparFiltros} className="text-blue-600 text-sm hover:underline font-medium">Ver todos</button>
          </div>
        ) : (
          <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4">
            {produtos.map(p => (
              <ProdutoCard key={p.id} produto={p} onAddCarrinho={handleAddCarrinho} />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}