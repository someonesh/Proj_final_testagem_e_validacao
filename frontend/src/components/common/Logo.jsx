export default function Logo({ size = 'md' }) {
  const sizes = {
    sm: { icon: 22, text: 'text-base' },
    md: { icon: 28, text: 'text-xl' },
    lg: { icon: 40, text: 'text-3xl' },
  };
  const s = sizes[size];

  return (
    <div className="flex items-center gap-2">
      <svg width={s.icon} height={s.icon} viewBox="0 0 32 32" fill="none">
        <rect width="32" height="32" rx="8" fill="#1D4ED8"/>
        <rect x="9" y="9" width="14" height="14" rx="2" fill="none" stroke="#93C5FD" strokeWidth="1.5"/>
        <rect x="13" y="13" width="6" height="6" rx="1" fill="#60A5FA"/>
        <line x1="16" y1="4" x2="16" y2="9" stroke="#93C5FD" strokeWidth="1.5" strokeLinecap="round"/>
        <line x1="16" y1="23" x2="16" y2="28" stroke="#93C5FD" strokeWidth="1.5" strokeLinecap="round"/>
        <line x1="4" y1="16" x2="9" y2="16" stroke="#93C5FD" strokeWidth="1.5" strokeLinecap="round"/>
        <line x1="23" y1="16" x2="28" y2="16" stroke="#93C5FD" strokeWidth="1.5" strokeLinecap="round"/>
        <line x1="7" y1="7" x2="10" y2="10" stroke="#93C5FD" strokeWidth="1" strokeLinecap="round"/>
        <line x1="25" y1="7" x2="22" y2="10" stroke="#93C5FD" strokeWidth="1" strokeLinecap="round"/>
        <line x1="7" y1="25" x2="10" y2="22" stroke="#93C5FD" strokeWidth="1" strokeLinecap="round"/>
        <line x1="25" y1="25" x2="22" y2="22" stroke="#93C5FD" strokeWidth="1" strokeLinecap="round"/>
      </svg>
      <span className={`${s.text} font-bold tracking-tight`}>
        <span className="text-blue-600">Tecno</span>
        <span className="text-slate-800">Loja</span>
      </span>
    </div>
  );
}