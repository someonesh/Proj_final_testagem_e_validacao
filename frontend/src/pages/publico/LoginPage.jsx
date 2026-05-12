import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { login } from '../../api/authApi';
import Logo from '../../components/common/Logo';

export default function LoginPage() {
  const { login: loginCtx } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [erro, setErro] = useState('');
  const [loading, setLoading] = useState(false);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setLoading(true);
    try {
      const res = await login(form);
      loginCtx(res.data);
      navigate(res.data.perfil === 'ADMIN' ? '/admin' : '/catalogo');
    } catch {
      setErro('Email ou password incorretos.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="h-screen flex overflow-hidden">

      {/* lado esquerdo — decorativo */}
      <div className="hidden lg:flex flex-col justify-between w-1/2 bg-slate-900 p-12 overflow-hidden">
        <Logo size="md" />

        <div>
          <h2 className="text-3xl font-bold text-white leading-tight mb-3">
            A tecnologia que<br />precisas, ao melhor preço.
          </h2>
          <p className="text-slate-400">Portáteis, periféricos e armazenamento de qualidade.</p>

          <div className="flex gap-10 mt-8">
            <div>
              <p className="text-2xl font-bold text-blue-400">500+</p>
              <p className="text-slate-400 text-sm mt-0.5">Produtos</p>
            </div>
            <div>
              <p className="text-2xl font-bold text-blue-400">100%</p>
              <p className="text-slate-400 text-sm mt-0.5">Original</p>
            </div>
            <div>
              <p className="text-2xl font-bold text-blue-400">5★</p>
              <p className="text-slate-400 text-sm mt-0.5">Avaliação</p>
            </div>
          </div>
        </div>

        <p className="text-slate-600 text-xs">© 2026 TecnoLoja. Todos os direitos reservados.</p>
      </div>

      {/* lado direito — formulário */}
      <div className="flex-1 flex items-center justify-center px-6 bg-slate-50 overflow-y-auto">
        <div className="w-full max-w-md py-8">
          <div className="lg:hidden mb-8 flex justify-center">
            <Logo size="md" />
          </div>

          <h1 className="text-2xl font-bold text-slate-800 mb-1">Bem-vindo de volta</h1>
          <p className="text-slate-500 text-sm mb-8">Inicia sessão para continuar</p>

          {erro && (
            <div className="bg-red-50 border border-red-200 text-red-600 rounded-xl px-4 py-3 mb-5 text-sm flex items-center gap-2">
              <span>⚠️</span> {erro}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1.5">Email</label>
              <input
                type="email" name="email" value={form.email} onChange={handleChange} required
                className="w-full border border-slate-300 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
                placeholder="email@exemplo.com"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1.5">Password</label>
              <input
                type="password" name="password" value={form.password} onChange={handleChange} required
                className="w-full border border-slate-300 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
                placeholder="••••••"
              />
            </div>
            <button
              type="submit" disabled={loading}
              className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-xl transition disabled:opacity-50 mt-2"
            >
              {loading ? 'A entrar...' : 'Entrar'}
            </button>
          </form>

          <p className="text-center text-sm text-slate-500 mt-6">
            Não tens conta?{' '}
            <Link to="/registo" className="text-blue-600 hover:underline font-medium">Criar conta</Link>
          </p>
        </div>
      </div>
    </div>
  );
}