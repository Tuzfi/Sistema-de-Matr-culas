import { useEffect, useState } from 'react';
import { api } from './api/client';
import LoginPage from './pages/LoginPage';
import AlunoView from './pages/AlunoView';
import ProfessorView from './pages/ProfessorView';
import SecretariaView from './pages/SecretariaView';

export default function App() {
  const [sessao, setSessao] = useState(null);
  const [verificando, setVerificando] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) {
      setVerificando(false);
      return;
    }
    api.me()
      .then(setSessao)
      .catch(() => localStorage.removeItem('token'))
      .finally(() => setVerificando(false));
  }, []);

  async function handleLogout() {
    await api.logout().catch(() => {});
    localStorage.removeItem('token');
    setSessao(null);
  }

  if (verificando) {
    return null;
  }

  if (!sessao) {
    return <LoginPage onLogin={setSessao} />;
  }

  return (
    <div>
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark" />
          <span>Sistema de Matrículas</span>
        </div>
        <div className="user-bar">
          <span>{sessao.nome} ({sessao.perfil})</span>
          <button className="btn btn-outline" onClick={handleLogout}>
            Sair
          </button>
        </div>
      </header>

      <main className="container">
        {sessao.perfil === 'ALUNO' && <AlunoView />}
        {sessao.perfil === 'PROFESSOR' && <ProfessorView />}
        {sessao.perfil === 'SECRETARIA' && <SecretariaView />}
      </main>
    </div>
  );
}
