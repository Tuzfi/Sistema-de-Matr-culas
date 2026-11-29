import { useState } from 'react';
import { api } from '../api/client';

export default function LoginPage({ onLogin }) {
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setCarregando(true);
    try {
      const sessao = await api.login(login.trim(), senha);
      localStorage.setItem('token', sessao.token);
      onLogin(sessao);
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className="login-wrapper">
      <div className="login-box">
        <h1>Sistema de Matrículas</h1>
        <p>Acesse com seu usuário e senha institucionais.</p>

        {erro && <div className="alert alert-error">{erro}</div>}

        <form className="login-form" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="login">Usuário</label>
            <input
              id="login"
              type="text"
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              placeholder="ex: aluno.keven"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="senha">Senha</label>
            <input
              id="senha"
              type="password"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              placeholder="••••••"
              required
            />
          </div>

          <button className="btn btn-primary" type="submit" disabled={carregando}>
            {carregando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <div className="demo-credentials">
          <strong>Contas iniciais (senha: 123456)</strong>
          <div>Secretaria: <span className="mono">sec</span></div>
          <div>Professor: <span className="mono">prof.joao</span></div>
          <div>Aluno: <span className="mono">aluno.keven</span></div>
        </div>
      </div>
    </div>
  );
}
