import { useEffect, useState } from 'react';
import { api } from '../api/client';

export default function ProfessorView() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [erro, setErro] = useState('');

  useEffect(() => {
    api.listarDisciplinasProfessor()
      .then(setDisciplinas)
      .catch((err) => setErro(err.message));
  }, []);

  async function verAlunos(disciplina) {
    setErro('');
    setSelecionada(disciplina);
    try {
      const lista = await api.listarAlunosDisciplina(disciplina.id);
      setAlunos(lista);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1 className="page-title">Minhas Disciplinas</h1>
          <p className="page-subtitle">Consulte os alunos matriculados em cada turma.</p>
        </div>
      </div>

      {erro && <div className="alert alert-error">{erro}</div>}

      <div className="card">
        <h2 className="card-title">Disciplinas Ministradas</h2>
        <table>
          <thead>
            <tr>
              <th>Código</th>
              <th>Nome</th>
              <th>Curso</th>
              <th>Semestre</th>
              <th>Inscritos</th>
              <th>Status</th>
              <th>Ação</th>
            </tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td className="mono">{d.codigo}</td>
                <td>{d.nome}</td>
                <td>{d.cursoNome}</td>
                <td className="mono">{d.semestre}</td>
                <td className="mono">{d.totalInscritos}/{d.maxAlunos}</td>
                <td>{d.status}</td>
                <td>
                  <button className="btn btn-outline" onClick={() => verAlunos(d)}>
                    Ver alunos
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {selecionada && (
        <div className="card">
          <h2 className="card-title">
            Alunos Matriculados — {selecionada.codigo} ({selecionada.nome})
          </h2>
          {alunos.length === 0 ? (
            <p className="page-subtitle">Nenhum aluno matriculado nesta disciplina até o momento.</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Matrícula</th>
                  <th>Nome</th>
                  <th>Login</th>
                </tr>
              </thead>
              <tbody>
                {alunos.map((a) => (
                  <tr key={a.id}>
                    <td className="mono">{a.matricula || '-'}</td>
                    <td>{a.nome}</td>
                    <td className="mono">{a.login}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </>
  );
}
