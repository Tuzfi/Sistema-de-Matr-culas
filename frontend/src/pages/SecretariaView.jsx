import { useEffect, useState } from 'react';
import { api } from '../api/client';

export default function SecretariaView() {
  const [aba, setAba] = useState('curriculo');
  const [semestres, setSemestres] = useState(['2026/2']);
  const [semestre, setSemestre] = useState('2026/2');
  const [novoSemestre, setNovoSemestre] = useState('');
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [alunos, setAlunos] = useState([]);
  const [cobrancas, setCobrancas] = useState([]);
  const [periodoAberto, setPeriodoAberto] = useState(true);
  const [mensagem, setMensagem] = useState('');
  const [erro, setErro] = useState('');

  const [editCursoId, setEditCursoId] = useState(null);
  const [novoCurso, setNovoCurso] = useState({ nome: '', creditos: 240 });

  const [editDiscId, setEditDiscId] = useState(null);
  const [novaDisc, setNovaDisc] = useState({
    codigo: '',
    nome: '',
    creditos: 4,
    tipo: 'OBRIGATORIA',
    cursoId: '',
    professorId: '',
  });

  const [novoProf, setNovoProf] = useState({ nome: '', login: '', senha: '', departamento: '' });
  const [novoAluno, setNovoAluno] = useState({ nome: '', login: '', senha: '', matricula: '', cursoId: '' });
  const [editUsuario, setEditUsuario] = useState(null);

  async function carregar(semestreAlvo = semestre) {
    try {
      const [cursList, cs, ds, ps, as, cur, cobs] = await Promise.all([
        api.listarCurriculos(),
        api.listarCursos(),
        api.listarDisciplinas(semestreAlvo),
        api.listarProfessores(),
        api.listarAlunos(),
        api.buscarCurriculo(semestreAlvo),
        api.listarTodasCobrancas(),
      ]);
      if (cursList.length > 0) {
        setSemestres(cursList.map((c) => c.semestre));
      }
      setCursos(cs);
      setDisciplinas(ds);
      setProfessores(ps);
      setAlunos(as);
      setPeriodoAberto(cur.periodoAberto);
      setCobrancas(cobs);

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
    carregar(semestre);
  }, [semestre]);

  async function handleGerarCurriculo(e) {
    e.preventDefault();
    if (!novoSemestre.trim()) return;
    setErro('');
    setMensagem('');
    try {
      const alvo = novoSemestre.trim();
      await api.gerarCurriculo(alvo);
      setNovoSemestre('');
      setSemestre(alvo);
      setMensagem(`Currículo do semestre ${alvo} gerado.`);
      await carregar(alvo);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function alternarPeriodo() {
    setErro('');
    setMensagem('');
    try {
      if (periodoAberto) {
        await api.encerrarPeriodo(semestre);
        setMensagem('Período encerrado. Disciplinas com menos de 3 inscritos foram canceladas.');
      } else {
        await api.abrirPeriodo(semestre);
        setMensagem('Período de matrículas reaberto.');
      }
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleSalvarCurso(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      const payload = { nome: novoCurso.nome, creditos: Number(novoCurso.creditos) };
      if (editCursoId) {
        await api.atualizarCurso(editCursoId, payload);
        setEditCursoId(null);
        setMensagem('Curso atualizado.');
      } else {
        await api.criarCurso(payload);
        setMensagem('Curso cadastrado.');
      }
      setNovoCurso({ nome: '', creditos: 240 });
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleExcluirCurso(id) {
    setErro('');
    setMensagem('');
    try {
      await api.excluirCurso(id);
      setMensagem('Curso excluído.');
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleSalvarDisciplina(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');
    try {
      const payload = { ...novaDisc, creditos: Number(novaDisc.creditos), semestre };
      if (editDiscId) {
        await api.atualizarDisciplina(editDiscId, payload);
        setEditDiscId(null);
        setMensagem('Disciplina atualizada.');
      } else {
        await api.criarDisciplina(payload);
        setMensagem('Disciplina adicionada ao currículo.');
      }
      setNovaDisc((prev) => ({ ...prev, codigo: '', nome: '', creditos: 4 }));
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleExcluirDisciplina(id) {
    setErro('');
    setMensagem('');
    try {
      await api.excluirDisciplina(id);
      setMensagem('Disciplina removida do currículo.');
      await carregar(semestre);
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
      await carregar(semestre);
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
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleSalvarEdicaoUsuario(e) {
    e.preventDefault();
    if (!editUsuario) return;
    setErro('');
    setMensagem('');
    try {
      await api.atualizarUsuario(editUsuario.id, {
        nome: editUsuario.nome,
        departamento: editUsuario.departamento,
        matricula: editUsuario.matricula,
        cursoId: editUsuario.cursoId,
      });
      setEditUsuario(null);
      setMensagem('Usuário atualizado.');
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleExcluirUsuario(id) {
    setErro('');
    setMensagem('');
    try {
      await api.excluirUsuario(id);
      setMensagem('Usuário removido.');
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1 className="page-title">Secretaria Acadêmica ({semestre})</h1>
          <p className="page-subtitle">
            Gerencie currículo semestral, cursos, disciplinas, usuários e período de matrículas.
          </p>
        </div>
        <div className="header-actions">
          <select
            className="select-compact"
            value={semestre}
            onChange={(e) => setSemestre(e.target.value)}
            aria-label="Semestre"
          >
            {semestres.map((s) => (
              <option key={s} value={s}>{s}</option>
            ))}
          </select>
          <button
            className={`btn ${periodoAberto ? 'btn-danger-outline' : 'btn-primary'}`}
            onClick={alternarPeriodo}
          >
            {periodoAberto ? 'Encerrar Período' : 'Reabrir Período'}
          </button>
        </div>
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
        <button className={`tab ${aba === 'cobrancas' ? 'active' : ''}`} onClick={() => setAba('cobrancas')}>
          Cobranças ({cobrancas.length})
        </button>
      </div>

      {aba === 'curriculo' && (
        <>
          <div className="card">
            <h2 className="card-title">Gerar Novo Currículo Semestral</h2>
            <form className="form-grid" onSubmit={handleGerarCurriculo}>
              <div className="field">
                <label>Semestre</label>
                <input
                  value={novoSemestre}
                  onChange={(e) => setNovoSemestre(e.target.value)}
                  placeholder="ex: 2027/1"
                  required
                />
              </div>
              <button className="btn btn-outline" type="submit">Gerar Currículo</button>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">{editDiscId ? 'Editar Disciplina' : 'Nova Disciplina'}</h2>
            <form className="form-grid" onSubmit={handleSalvarDisciplina}>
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
                <label>Créditos</label>
                <input
                  type="number"
                  min="1"
                  value={novaDisc.creditos}
                  onChange={(e) => setNovaDisc({ ...novaDisc, creditos: e.target.value })}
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
                <label>Curso</label>
                <select
                  value={novaDisc.cursoId}
                  onChange={(e) => setNovaDisc({ ...novaDisc, cursoId: e.target.value })}
                >
                  {cursos.map((c) => (
                    <option key={c.id} value={c.id}>{c.nome}</option>
                  ))}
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
              <div className="actions-cell">
                <button className="btn btn-primary" type="submit">
                  {editDiscId ? 'Salvar' : 'Adicionar'}
                </button>
                {editDiscId && (
                  <button
                    className="btn btn-outline"
                    type="button"
                    onClick={() => {
                      setEditDiscId(null);
                      setNovaDisc((prev) => ({ ...prev, codigo: '', nome: '', creditos: 4 }));
                    }}
                  >
                    Cancelar
                  </button>
                )}
              </div>
            </form>
          </div>

          <div className="card">
            <h2 className="card-title">Disciplinas do Semestre ({semestre})</h2>
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nome</th>
                  <th>Curso</th>
                  <th>Créd.</th>
                  <th>Tipo</th>
                  <th>Professor</th>
                  <th>Inscritos</th>
                  <th>Status</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {disciplinas.map((d) => (
                  <tr key={d.id}>
                    <td className="mono">{d.codigo}</td>
                    <td>{d.nome}</td>
                    <td>{d.cursoNome}</td>
                    <td className="mono">{d.creditos}</td>
                    <td>{d.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                    <td>{d.professorNome}</td>
                    <td className="mono">{d.totalInscritos}/{d.maxAlunos}</td>
                    <td>
                      <span className={`tag ${d.status === 'CANCELADA' ? 'tag-danger' : d.status === 'ATIVA' ? 'tag-success' : 'tag-blue'}`}>
                        {d.status}
                      </span>
                    </td>
                    <td className="actions-cell">
                      <button
                        className="btn btn-outline"
                        onClick={() => {
                          setEditDiscId(d.id);
                          setNovaDisc({
                            codigo: d.codigo,
                            nome: d.nome,
                            creditos: d.creditos,
                            tipo: d.tipo,
                            cursoId: d.cursoId,
                            professorId: d.professorId,
                          });
                        }}
                      >
                        Editar
                      </button>
                      <button className="btn btn-danger-outline" onClick={() => handleExcluirDisciplina(d.id)}>
                        Excluir
                      </button>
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
            <h2 className="card-title">{editCursoId ? 'Editar Curso' : 'Novo Curso'}</h2>
            <form className="form-grid" onSubmit={handleSalvarCurso}>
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
              <div className="actions-cell">
                <button className="btn btn-primary" type="submit">
                  {editCursoId ? 'Salvar' : 'Cadastrar Curso'}
                </button>
                {editCursoId && (
                  <button
                    className="btn btn-outline"
                    type="button"
                    onClick={() => {
                      setEditCursoId(null);
                      setNovoCurso({ nome: '', creditos: 240 });
                    }}
                  >
                    Cancelar
                  </button>
                )}
              </div>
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
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {cursos.map((c) => (
                  <tr key={c.id}>
                    <td>{c.nome}</td>
                    <td className="mono">{c.creditos}</td>
                    <td className="mono">{c.disciplinaIds?.length || 0}</td>
                    <td className="actions-cell">
                      <button
                        className="btn btn-outline"
                        onClick={() => {
                          setEditCursoId(c.id);
                          setNovoCurso({ nome: c.nome, creditos: c.creditos });
                        }}
                      >
                        Editar
                      </button>
                      <button className="btn btn-danger-outline" onClick={() => handleExcluirCurso(c.id)}>
                        Excluir
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {aba === 'usuarios' && (
        <>
          {editUsuario && (
            <div className="card">
              <h2 className="card-title">Editar Usuário ({editUsuario.login})</h2>
              <form className="form-grid" onSubmit={handleSalvarEdicaoUsuario}>
                <div className="field">
                  <label>Nome</label>
                  <input
                    value={editUsuario.nome}
                    onChange={(e) => setEditUsuario({ ...editUsuario, nome: e.target.value })}
                    required
                  />
                </div>
                {editUsuario.perfil === 'PROFESSOR' && (
                  <div className="field">
                    <label>Departamento</label>
                    <input
                      value={editUsuario.departamento || ''}
                      onChange={(e) => setEditUsuario({ ...editUsuario, departamento: e.target.value })}
                      required
                    />
                  </div>
                )}
                {editUsuario.perfil === 'ALUNO' && (
                  <>
                    <div className="field">
                      <label>Matrícula</label>
                      <input
                        value={editUsuario.matricula || ''}
                        onChange={(e) => setEditUsuario({ ...editUsuario, matricula: e.target.value })}
                        required
                      />
                    </div>
                    <div className="field">
                      <label>Curso</label>
                      <select
                        value={editUsuario.cursoId || ''}
                        onChange={(e) => setEditUsuario({ ...editUsuario, cursoId: e.target.value })}
                      >
                        {cursos.map((c) => (
                          <option key={c.id} value={c.id}>{c.nome}</option>
                        ))}
                      </select>
                    </div>
                  </>
                )}
                <div className="actions-cell">
                  <button className="btn btn-primary" type="submit">Salvar</button>
                  <button className="btn btn-outline" type="button" onClick={() => setEditUsuario(null)}>
                    Cancelar
                  </button>
                </div>
              </form>
            </div>
          )}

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
              <div className="field">
                <label>Curso</label>
                <select
                  value={novoAluno.cursoId}
                  onChange={(e) => setNovoAluno({ ...novoAluno, cursoId: e.target.value })}
                >
                  {cursos.map((c) => (
                    <option key={c.id} value={c.id}>{c.nome}</option>
                  ))}
                </select>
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
                  <th>Detalhe</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {[...professores, ...alunos].map((u) => (
                  <tr key={u.id}>
                    <td>{u.nome}</td>
                    <td className="mono">{u.login}</td>
                    <td><span className="tag">{u.perfil}</span></td>
                    <td className="mono">{u.matricula ? `Mat: ${u.matricula}` : u.departamento || '-'}</td>
                    <td className="actions-cell">
                      <button className="btn btn-outline" onClick={() => setEditUsuario(u)}>
                        Editar
                      </button>
                      <button className="btn btn-danger-outline" onClick={() => handleExcluirUsuario(u.id)}>
                        Excluir
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {aba === 'cobrancas' && (
        <div className="card">
          <h2 className="card-title">Notificações Enviadas ao Sistema de Cobranças</h2>
          {cobrancas.length === 0 ? (
            <p className="page-subtitle">Nenhuma notificação de cobrança registrada ainda.</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Aluno (ID)</th>
                  <th>Semestre</th>
                  <th>Créditos</th>
                  <th>Detalhamento</th>
                  <th>Data</th>
                </tr>
              </thead>
              <tbody>
                {cobrancas.map((c) => (
                  <tr key={c.id}>
                    <td className="mono">{c.alunoId}</td>
                    <td className="mono">{c.semestre}</td>
                    <td className="mono">{c.totalCreditos}</td>
                    <td>{c.mensagem}</td>
                    <td className="mono">{new Date(c.dataNotificacao).toLocaleString('pt-BR')}</td>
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
