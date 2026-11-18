import { useEffect, useState } from 'react';
import { Link, NavLink, Route, Routes } from 'react-router-dom';
import { verifierSante } from './api';
import { classesBouton, cx } from './components/ui';
import NotesPage from './pages/NotesPage';
import NoteDetailPage from './pages/NoteDetailPage';
import NouvelleNotePage from './pages/NouvelleNotePage';
import RapportPage from './pages/RapportPage';

function EtatApi() {
  const [enLigne, setEnLigne] = useState<boolean>();

  useEffect(() => {
    let actif = true;
    const verifier = () => verifierSante().then((ok) => actif && setEnLigne(ok));
    verifier();
    const minuterie = window.setInterval(verifier, 30_000);
    return () => {
      actif = false;
      window.clearInterval(minuterie);
    };
  }, []);

  return (
    <span className="hidden items-center gap-2 text-xs text-zinc-500 sm:inline-flex" title="GET /sante">
      <span className="relative flex h-2 w-2">
        {enLigne && <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-400 opacity-60" />}
        <span
          className={cx(
            'relative inline-flex h-2 w-2 rounded-full',
            enLigne === undefined ? 'bg-zinc-400' : enLigne ? 'bg-emerald-500' : 'bg-rose-500',
          )}
        />
      </span>
      {enLigne === undefined ? 'Connexion…' : enLigne ? 'API en ligne' : 'API hors ligne'}
    </span>
  );
}

function LienMenu({ vers, children }: { vers: string; children: string }) {
  return (
    <NavLink
      to={vers}
      end={vers === '/'}
      className={({ isActive }) =>
        cx(
          'rounded-md px-3 py-1.5 text-sm font-medium transition-colors',
          isActive
            ? 'bg-zinc-100 text-zinc-900 dark:bg-zinc-800 dark:text-zinc-100'
            : 'text-zinc-500 hover:text-zinc-900 dark:hover:text-zinc-100',
        )
      }
    >
      {children}
    </NavLink>
  );
}

function PageIntrouvable() {
  return (
    <div className="py-24 text-center">
      <p className="font-mono text-sm text-zinc-500">404</p>
      <h1 className="mt-2 text-2xl font-semibold tracking-tight">Page introuvable</h1>
      <Link to="/" className={cx(classesBouton('secondaire'), 'mt-6')}>
        Retour aux notes
      </Link>
    </div>
  );
}

export default function App() {
  return (
    <div className="relative isolate min-h-screen">
      {/* Halo discret en haut de page */}
      <div
        aria-hidden
        className="pointer-events-none absolute inset-x-0 top-0 -z-10 h-80 bg-[radial-gradient(ellipse_at_top,rgba(99,102,241,0.14),transparent_65%)]"
      />

      <header className="sticky top-0 z-20 border-b border-zinc-200/70 bg-zinc-50/70 backdrop-blur-xl dark:border-zinc-800/70 dark:bg-zinc-950/70">
        <div className="mx-auto flex h-14 max-w-6xl items-center gap-4 px-4 sm:px-6">
          <Link to="/" className="flex items-center gap-2.5">
            <span className="grid h-7 w-7 place-items-center rounded-lg bg-gradient-to-br from-indigo-500 to-violet-600 text-sm font-semibold text-white shadow-sm">
              N
            </span>
            <span className="text-sm font-semibold tracking-tight">NotaFrais</span>
          </Link>
          <nav className="flex items-center gap-1">
            <LienMenu vers="/">Notes</LienMenu>
            <LienMenu vers="/rapports">Rapports</LienMenu>
          </nav>
          <div className="ml-auto flex items-center gap-4">
            <EtatApi />
            <Link to="/notes/nouvelle" className={classesBouton('primaire')}>
              <span className="text-base leading-none">+</span>
              <span className="hidden sm:inline">Nouvelle note</span>
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-8 sm:px-6 sm:py-10">
        <Routes>
          <Route path="/" element={<NotesPage />} />
          <Route path="/notes/nouvelle" element={<NouvelleNotePage />} />
          <Route path="/notes/:id" element={<NoteDetailPage />} />
          <Route path="/rapports" element={<RapportPage />} />
          <Route path="*" element={<PageIntrouvable />} />
        </Routes>
      </main>
    </div>
  );
}
