import { useEffect, useState } from 'react';
import { api } from '../api/client';

const SEMESTRE_ATUAL = '2026/2';

export default function SecretariaView() {
  const [aba, setAba] = useState('curriculo');
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [alunos, setAlunos] = useState([]);
  const [periodoAberto, setPeriodoAberto] = useState(true);
  const [mensagem, setMensagem] = useState('');
  const [erro, setErro] = useState('');

  const [novoCurso, setNovoCurso] = useState({ nome: '', creditos: 240 });
  const [novaDisc, setNovaDisc] = useState({
    codigo: '',
    nome: '',
    creditos: 4,
    tipo: 'OBRIGATORIA',
    cursoId: '',
    professorId: '',
    semestre: SEMESTRE_ATUAL,
  });
  const [novoProf, setNovoProf] = useState({ nome: '', login: '', senha: '', departamento: '' });
  const [novoAluno, setNovoAluno] = useState({ nome: '', login: '', senha: '', matricula: '', cursoId: '' });

  async function carregar() {
    try {
      const [cs, ds, ps, as, cur] = await Promise.all([
        api.listarCursos(),
        api.listarDisciplinas(SEMESTRE_ATUAL),
        api.listarProfessores(),
        api.listarAlunos(),
        api.buscarCurriculo(SEMESTRE_ATUAL),
      ]);
      setCursos(cs);
      setDisciplinas(ds);
      setProfessores(ps);
      setAlunos(as);
      setPeriodoAberto(cur.periodoAberto);

      if (cs.length > 0) {
        setNovaDisc((prev) => ({ ...prev, cursoId: prev.cursoId || cs[0].id }));
        setNovoAluno((prev) => ({ ...prev, cursoId: prev.cursoId || cs[0].id }));
      }
      if (ps.length > 0) {
        setNovaDisc((prev) => ({ ...prev, professorId: prev.professorId || ps[0].id }));
      }
    } catch (err) {
      setErro(err.message);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  async function alternarPeriodo() {
    setErro('');
    setMensagem('');
    try {
      if (periodoAberto) {
        await api.encerrarPeriodo(SEMESTRE_ATUAL);
        setMensagem('Período encerrado. Disciplinas com menos de 3 inscritos foram canceladas.');
      } else {
        await api.abrirPeriodo(SEMESTRE_ATUAL);
        setMensagem('Período de matrículas reaberto.');
      }
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleCriarCurso(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      await api.criarCurso({ nome: novoCurso.nome, creditos: Number(novoCurso.creditos) });
      setNovoCurso({ nome: '', creditos: 240 });
      setMensagem('Curso cadastrado.');
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleCriarDisciplina(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      await api.criarDisciplina({ ...novaDisc, creditos: Number(novaDisc.creditos) });
      setNovaDisc((prev) => ({ ...prev, codigo: '', nome: '' }));
      setMensagem('Disciplina adicionada ao currículo.');
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleCadastrarProf(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      await api.cadastrarProfessor(novoProf);
      setNovoProf({ nome: '', login: '', senha: '', departamento: '' });
      setMensagem('Professor cadastrado.');
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleCadastrarAluno(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      await api.cadastrarAluno(novoAluno);
      setNovoAluno((prev) => ({ ...prev, nome: '', login: '', senha: '', matricula: '' }));
      setMensagem('Aluno cadastrado.');
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1 className="page-title">Secretaria Acadêmica ({SEMESTRE_ATUAL})</h1>
          <p className="page-subtitle">
            Gerencie currículo, cursos, usuários e o período de matrículas.
          </p>
        </div>
        <button
          className={`btn ${periodoAberto ? 'btn-danger-outline' : 'btn-primary'}`}
          onClick={alternarPeriodo}
        >
          {periodoAberto ? 'Encerrar Período de Matrículas' : 'Reabrir Período de Matrículas'}
        </button>
      </div>

      {erro && <div className="alert alert-error">{erro}</div>}
      {mensagem && <div className="alert alert-info">{mensagem}</div>}

      <div className="tabs">
        <button className={`tab ${aba === 'curriculo' ? 'active' : ''}`} onClick={() => setAba('curriculo')}>
          Currículo e Disciplinas
        </button>
        <button className={`tab ${aba === 'cursos' ? 'active' : ''}`} onClick={() => setAba('cursos')}>
          Cursos
        </button>
        <button className={`tab ${aba === 'usuarios' ? 'active' : ''}`} onClick={() => setAba('usuarios')}>
          Professores e Alunos
        </button>
      </div>

      {aba === 'curriculo' && (
        <>
          <div className="card">
            <h2 className="card-title">Nova Disciplina</h2>
            <form className="form-grid" onSubmit={handleCriarDisciplina}>
              <div className="field">
                <label>Código</label>
                <input
                  value={novaDisc.codigo}
                  onChange={(e) => setNovaDisc({ ...novaDisc, codigo: e.target.value })}
                  placeholder="ESW06"
                  required
                />
              </div>
              <div className="field">
                <label>Nome</label>
                <input
                  value={novaDisc.nome}
                  onChange={(e) => setNovaDisc({ ...novaDisc, nome: e.target.value })}
                  placeholder="Engenharia Experimental"
                  required
                />
              </div>
              <div className="field">
                <label>Tipo</label>
                <select
                  value={novaDisc.tipo}
                  onChange={(e) => setNovaDisc({ ...novaDisc, tipo: e.target.value })}
                >
                  <option value="OBRIGATORIA">Obrigatória</option>
                  <option value="OPTATIVA">Optativa</option>
                </select>
              </div>
              <div className="field">
                <label>Professor</label>
                <select
                  value={novaDisc.professorId}
                  onChange={(e) => setNovaDisc({ ...novaDisc, professorId: e.target.value })}
                >
                  {professores.map((p) => (
                    <option key={p.id} value={p.id}>{p.nome}</option>
                  ))}
                </select>
              </div>
              <button className="btn btn-primary" type="submit">Adicionar</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Disciplinas do Semestre</h2>
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nome</th>
                  <th>Tipo</th>
                  <th>Professor</th>
                  <th>Inscritos</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {disciplinas.map((d) => (
                  <tr key={d.id}>
                    <td className="mono">{d.codigo}</td>
                    <td>{d.nome}</td>
                    <td>{d.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                    <td>{d.professorNome}</td>
                    <td className="mono">{d.totalInscritos}/{d.maxAlunos}</td>
                    <td>
                      <span className={`tag ${d.status === 'CANCELADA' ? 'tag-danger' : d.status === 'ATIVA' ? 'tag-success' : 'tag-blue'}`}>
                        {d.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {aba === 'cursos' && (
        <>
          <div className="card">
            <h2 className="card-title">Novo Curso</h2>
            <form className="form-grid" onSubmit={handleCriarCurso}>
              <div className="field">
                <label>Nome do Curso</label>
                <input
                  value={novoCurso.nome}
                  onChange={(e) => setNovoCurso({ ...novoCurso, nome: e.target.value })}
                  placeholder="Ciência da Computação"
                  required
                />
              </div>
              <div className="field">
                <label>Créditos</label>
                <input
                  type="number"
                  min="1"
                  value={novoCurso.creditos}
                  onChange={(e) => setNovoCurso({ ...novoCurso, creditos: e.target.value })}
                  required
                />
              </div>
              <button className="btn btn-primary" type="submit">Cadastrar Curso</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Cursos Cadastrados</h2>
            <table>
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>Créditos</th>
                  <th>Disciplinas</th>
                </tr>
              </thead>
              <tbody>
                {cursos.map((c) => (
                  <tr key={c.id}>
                    <td>{c.nome}</td>
                    <td className="mono">{c.creditos}</td>
                    <td className="mono">{c.disciplinaIds?.length || 0}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {aba === 'usuarios' && (
        <>
          <div className="card">
            <h2 className="card-title">Cadastrar Professor</h2>
            <form className="form-grid" onSubmit={handleCadastrarProf}>
              <div className="field">
                <label>Nome</label>
                <input value={novoProf.nome} onChange={(e) => setNovoProf({ ...novoProf, nome: e.target.value })} required />
              </div>
              <div className="field">
                <label>Login</label>
                <input value={novoProf.login} onChange={(e) => setNovoProf({ ...novoProf, login: e.target.value })} required />
              </div>
              <div className="field">
                <label>Senha</label>
                <input type="password" value={novoProf.senha} onChange={(e) => setNovoProf({ ...novoProf, senha: e.target.value })} required />
              </div>
              <div className="field">
                <label>Departamento</label>
                <input value={novoProf.departamento} onChange={(e) => setNovoProf({ ...novoProf, departamento: e.target.value })} required />
              </div>
              <button className="btn btn-primary" type="submit">Cadastrar</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Cadastrar Aluno</h2>
            <form className="form-grid" onSubmit={handleCadastrarAluno}>
              <div className="field">
                <label>Nome</label>
                <input value={novoAluno.nome} onChange={(e) => setNovoAluno({ ...novoAluno, nome: e.target.value })} required />
              </div>
              <div className="field">
                <label>Login</label>
                <input value={novoAluno.login} onChange={(e) => setNovoAluno({ ...novoAluno, login: e.target.value })} required />
              </div>
              <div className="field">
                <label>Senha</label>
                <input type="password" value={novoAluno.senha} onChange={(e) => setNovoAluno({ ...novoAluno, senha: e.target.value })} required />
              </div>
              <div className="field">
                <label>Matrícula</label>
                <input value={novoAluno.matricula} onChange={(e) => setNovoAluno({ ...novoAluno, matricula: e.target.value })} required />
              </div>
              <button className="btn btn-primary" type="submit">Cadastrar</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Usuários Cadastrados ({professores.length} professores, {alunos.length} alunos)</h2>
            <table>
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>Login</th>
                  <th>Perfil</th>
                </tr>
              </thead>
              <tbody>
                {[...professores, ...alunos].map((u) => (
                  <tr key={u.id}>
                    <td>{u.nome}</td>
                    <td className="mono">{u.login}</td>
                    <td><span className="tag">{u.perfil}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </>
  );
}
