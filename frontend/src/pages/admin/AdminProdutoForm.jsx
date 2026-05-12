import { useState, useEffect, useRef } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { obterProduto, criarProduto, editarProduto, listarCategorias } from '../../api/produtosApi';

export default function AdminProdutoForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdicao = !!id;
  const fileInputRef = useRef(null);

  const [form, setForm] = useState({
    nome: '', descricao: '', preco: '', stock: '', imagemUrl: '', categoriaId: ''
  });
  const [categorias, setCategorias] = useState([]);
  const [erro, setErro] = useState('');
  const [loading, setLoading] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  useEffect(() => {
    listarCategorias().then(r => setCategorias(r.data));
    if (isEdicao) {
      obterProduto(id).then(r => {
        setForm({
          nome: r.data.nome || '',
          descricao: r.data.descricao || '',
          preco: r.data.preco || '',
          stock: r.data.stock || '',
          imagemUrl: r.data.imagemUrl || '',
          categoriaId: r.data.categoriaId || '',
        });
        if (r.data.imagemUrl) setPreviewUrl(r.data.imagemUrl);
      });
    }
  }, [id]);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  function handleFileChange(e) {
    const file = e.target.files[0];
    if (!file) return;

    // converte para base64 e usa como URL
    const reader = new FileReader();
    reader.onloadend = () => {
      const base64 = reader.result;
      setPreviewUrl(base64);
      setForm(f => ({ ...f, imagemUrl: base64 }));
    };
    reader.readAsDataURL(file);
  }

  function handleRemoverImagem() {
    setPreviewUrl('');
    setForm(f => ({ ...f, imagemUrl: '' }));
    if (fileInputRef.current) fileInputRef.current.value = '';
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setLoading(true);
    try {
      const dados = {
        ...form,
        preco: parseFloat(form.preco),
        stock: parseInt(form.stock),
        categoriaId: form.categoriaId ? parseInt(form.categoriaId) : null,
      };
      if (isEdicao) { await editarProduto(id, dados); }
      else { await criarProduto(dados); }
      navigate('/admin/produtos');
    } catch (err) {
      setErro(err.response?.data || 'Erro ao guardar produto.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="max-w-2xl mx-auto px-4 py-10">
      <button
        onClick={() => navigate('/admin/produtos')}
        className="text-sm text-slate-500 hover:text-blue-600 mb-6 flex items-center gap-1 transition"
      >
        ← Voltar aos produtos
      </button>

      <h1 className="text-2xl font-bold text-slate-800 mb-6">
        {isEdicao ? 'Editar produto' : 'Novo produto'}
      </h1>

      {erro && (
        <div className="bg-red-50 border border-red-200 text-red-600 rounded-xl px-4 py-3 mb-5 text-sm">
          {erro}
        </div>
      )}

      <form onSubmit={handleSubmit} className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-5">

        {/* IMAGEM */}
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-2">Imagem do produto</label>

          {previewUrl ? (
            <div className="relative w-full h-52 rounded-xl overflow-hidden border border-slate-200 bg-slate-100">
              <img src={previewUrl} alt="preview" className="w-full h-full object-cover" />
              <button
                type="button"
                onClick={handleRemoverImagem}
                className="absolute top-2 right-2 bg-white border border-slate-200 text-slate-600 text-xs px-3 py-1.5 rounded-lg hover:bg-red-50 hover:text-red-500 hover:border-red-200 transition shadow-sm"
              >
                Remover
              </button>
            </div>
          ) : (
            <div
              onClick={() => fileInputRef.current?.click()}
              className="w-full h-52 rounded-xl border-2 border-dashed border-slate-200 bg-slate-50 flex flex-col items-center justify-center cursor-pointer hover:border-blue-400 hover:bg-blue-50 transition"
            >
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="#94A3B8" strokeWidth="1.5" className="mb-2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="17 8 12 3 7 8"/>
                <line x1="12" y1="3" x2="12" y2="15"/>
              </svg>
              <p className="text-sm text-slate-500 font-medium">Clica para carregar imagem</p>
              <p className="text-xs text-slate-400 mt-1">PNG, JPG até 5MB</p>
            </div>
          )}

          <input
            ref={fileInputRef}
            type="file"
            accept="image/*"
            onChange={handleFileChange}
            className="hidden"
          />
        </div>

        {/* NOME */}
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1.5">Nome do produto *</label>
          <input
            type="text" name="nome" value={form.nome} onChange={handleChange} required
            className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            placeholder="Ex: MacBook Pro M3"
          />
        </div>

        {/* DESCRIÇÃO */}
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1.5">Descrição</label>
          <textarea
            name="descricao" value={form.descricao} onChange={handleChange} rows={3}
            className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none"
            placeholder="Descrição detalhada do produto..."
          />
        </div>

        {/* PREÇO + STOCK */}
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1.5">Preço (MZN) *</label>
            <input
              type="number" name="preco" value={form.preco} onChange={handleChange} required min="0.01" step="0.01"
              className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="0.00"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1.5">Stock *</label>
            <input
              type="number" name="stock" value={form.stock} onChange={handleChange} required min="0"
              className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="0"
            />
          </div>
        </div>

        {/* CATEGORIA */}
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1.5">Categoria</label>
          <select
            name="categoriaId" value={form.categoriaId} onChange={handleChange}
            className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
          >
            <option value="">Sem categoria</option>
            {categorias.map(c => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </div>

        {/* BOTÕES */}
        <div className="flex gap-3 pt-2">
          <button
            type="button" onClick={() => navigate('/admin/produtos')}
            className="flex-1 border border-slate-300 text-slate-600 font-medium py-2.5 rounded-xl hover:bg-slate-50 transition text-sm"
          >
            Cancelar
          </button>
          <button
            type="submit" disabled={loading}
            className="flex-1 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 rounded-xl transition disabled:opacity-50 text-sm"
          >
            {loading ? 'A guardar...' : isEdicao ? 'Guardar alterações' : 'Criar produto'}
          </button>
        </div>
      </form>
    </div>
  );
}