const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

async function request(path, options = {}) {
  const token = localStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.erro || 'Erro ao comunicar com o servidor.');
  }
  return data;
}

export const api = {
  login: (login, senha) =>
    request('/auth/login', { method: 'POST', body: JSON.stringify({ login, senha }) }),
  logout: () => request('/auth/logout', { method: 'POST' }),
  me: () => request('/auth/me'),

  listarCurriculos: () => request('/secretaria/curriculos/todos'),
  buscarCurriculo: (semestre = '2026/2') =>
    request(`/secretaria/curriculos?semestre=${encodeURIComponent(semestre)}`),
  gerarCurriculo: (semestre) =>
    request('/secretaria/curriculos', { method: 'POST', body: JSON.stringify({ semestre }) }),
  abrirPeriodo: (semestre = '2026/2') =>
    request(`/secretaria/curriculos/abrir?semestre=${encodeURIComponent(semestre)}`, { method: 'POST' }),
  encerrarPeriodo: (semestre = '2026/2') =>
    request(`/secretaria/curriculos/encerrar?semestre=${encodeURIComponent(semestre)}`, { method: 'POST' }),

  listarCursos: () => request('/secretaria/cursos'),
  criarCurso: (payload) =>
    request('/secretaria/cursos', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarCurso: (id, payload) =>
    request(`/secretaria/cursos/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirCurso: (id) => request(`/secretaria/cursos/${id}`, { method: 'DELETE' }),

  listarDisciplinas: (semestre = '2026/2') =>
    request(`/secretaria/disciplinas?semestre=${encodeURIComponent(semestre)}`),
  criarDisciplina: (payload) =>
    request('/secretaria/disciplinas', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarDisciplina: (id, payload) =>
    request(`/secretaria/disciplinas/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirDisciplina: (id) => request(`/secretaria/disciplinas/${id}`, { method: 'DELETE' }),

  listarProfessores: () => request('/secretaria/professores'),
  cadastrarProfessor: (payload) =>
    request('/secretaria/professores', { method: 'POST', body: JSON.stringify(payload) }),
  listarAlunos: () => request('/secretaria/alunos'),
  cadastrarAluno: (payload) =>
    request('/secretaria/alunos', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarUsuario: (id, payload) =>
    request(`/secretaria/usuarios/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirUsuario: (id) => request(`/secretaria/usuarios/${id}`, { method: 'DELETE' }),
  listarTodasCobrancas: () => request('/secretaria/cobrancas'),

  listarMinhasMatriculas: (semestre = '2026/2') =>
    request(`/matriculas?semestre=${encodeURIComponent(semestre)}`),
  matricular: (disciplinaId, semestre = '2026/2') =>
    request('/matriculas', { method: 'POST', body: JSON.stringify({ disciplinaId, semestre }) }),
  cancelarMatricula: (id) => request(`/matriculas/${id}`, { method: 'DELETE' }),
  listarCobrancas: () => request('/matriculas/cobrancas'),

  listarDisciplinasProfessor: () => request('/professor/disciplinas'),
  listarAlunosDisciplina: (id) => request(`/professor/disciplinas/${id}/alunos`),
};
