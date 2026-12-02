import { useEffect, useState } from 'react';
import { api } from '../api/client';

export default function AlunoView() {
  const [semestres, setSemestres] = useState(['2026/2']);
  const [semestre, setSemestre] = useState('2026/2');
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [cobrancas, setCobrancas] = useState([]);
  const [periodoAberto, setPeriodoAberto] = useState(true);
  const [mensagem, setMensagem] = useState('');
  const [erro, setErro] = useState('');

  async function carregar(semestreSelecionado = semestre) {
    try {
      const [curriculos, discs, mats, cobs, curriculo] = await Promise.all([
        api.listarCurriculos(),
        api.listarDisciplinas(semestreSelecionado),
        api.listarMinhasMatriculas(semestreSelecionado),
        api.listarCobrancas(),
        api.buscarCurriculo(semestreSelecionado),
      ]);
      if (curriculos.length > 0) {
        setSemestres(curriculos.map((c) => c.semestre));
      }
      setDisciplinas(discs);
      setMatriculas(mats);
      setCobrancas(cobs);
      setPeriodoAberto(curriculo.periodoAberto);
    } catch (err) {
      setErro(err.message);
    }
  }

  useEffect(() => {
    carregar(semestre);
  }, [semestre]);

  async function handleMatricular(disciplinaId) {
    setErro('');
    setMensagem('');
    try {
      await api.matricular(disciplinaId, semestre);
      setMensagem('Matrícula realizada e sistema de cobranças notificado.');
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleCancelar(matriculaId) {
    setErro('');
    setMensagem('');
    try {
      await api.cancelarMatricula(matriculaId);
      setMensagem('Matrícula cancelada e cobrança atualizada.');
      await carregar(semestre);
    } catch (err) {
      setErro(err.message);
    }
  }

  const obrigatoriasCount = matriculas.filter((m) => m.tipo === 'OBRIGATORIA').length;
  const optativasCount = matriculas.filter((m) => m.tipo === 'OPTATIVA').length;
  const matriculasPorDisciplina = new Map(matriculas.map((m) => [m.disciplinaId, m]));

  return (
    <>
      <div className="page-header">
        <div>
          <h1 className="page-title">Matrícula Semestral ({semestre})</h1>
          <p className="page-subtitle">
            Selecione até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas (alternativas).
          </p>
        </div>
        <div className="header-actions">
          <select
            className="select-compact"
            value={semestre}
            onChange={(e) => setSemestre(e.target.value)}
            aria-label="Selecionar semestre"
          >
            {semestres.map((s) => (
              <option key={s} value={s}>{s}</option>
            ))}
          </select>
          <span className={`tag ${periodoAberto ? 'tag-blue' : 'tag-danger'}`}>
            Período {periodoAberto ? 'Aberto' : 'Encerrado'}
          </span>
        </div>
      </div>

      {erro && <div className="alert alert-error">{erro}</div>}
      {mensagem && <div className="alert alert-info">{mensagem}</div>}

      <div className="summary-row">
        <div className="summary-item">
          <div className="summary-label">Obrigatórias (1ª opção)</div>
          <div className="summary-value">{obrigatoriasCount} / 4</div>
        </div>
        <div className="summary-item">
          <div className="summary-label">Optativas (alternativas)</div>
          <div className="summary-value">{optativasCount} / 2</div>
        </div>
        <div className="summary-item">
          <div className="summary-label">Notificações de cobrança</div>
          <div className="summary-value">{cobrancas.length}</div>
        </div>
      </div>

      <div className="card">
        <h2 className="card-title">Currículo Ofertado</h2>
        <table>
          <thead>
            <tr>
              <th>Código</th>
              <th>Disciplina</th>
              <th>Curso</th>
              <th>Créd.</th>
              <th>Tipo</th>
              <th>Professor</th>
              <th>Vagas</th>
              <th>Status</th>
              <th>Ação</th>
            </tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => {
              const matricula = matriculasPorDisciplina.get(d.id);
              const statusClass =
                d.status === 'CANCELADA'
                  ? 'tag-danger'
                  : d.status === 'ATIVA'
                  ? 'tag-success'
                  : 'tag-blue';
              return (
                <tr key={d.id}>
                  <td className="mono">{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{d.cursoNome}</td>
                  <td className="mono">{d.creditos}</td>
                  <td>
                    <span className={`tag ${d.tipo === 'OBRIGATORIA' ? 'tag-blue' : ''}`}>
                      {d.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}
                    </span>
                  </td>
                  <td>{d.professorNome}</td>
                  <td className="mono">{d.totalInscritos}/{d.maxAlunos}</td>
                  <td><span className={`tag ${statusClass}`}>{d.status}</span></td>
                  <td>
                    {matricula ? (
                      <button
                        className="btn btn-danger-outline"
                        disabled={!periodoAberto}
                        onClick={() => handleCancelar(matricula.id)}
                      >
                        Cancelar
                      </button>
                    ) : (
                      <button
                        className="btn btn-primary"
                        disabled={!periodoAberto || d.status !== 'ABERTA'}
                        onClick={() => handleMatricular(d.id)}
                      >
                        Matricular
                      </button>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {cobrancas.length > 0 && (
        <div className="card">
          <h2 className="card-title">Histórico de Notificações ao Sistema de Cobranças</h2>
          <table>
            <thead>
              <tr>
                <th>Semestre</th>
                <th>Créditos</th>
                <th>Detalhamento</th>
                <th>Data</th>
              </tr>
            </thead>
            <tbody>
              {cobrancas.map((c) => (
                <tr key={c.id}>
                  <td className="mono">{c.semestre}</td>
                  <td className="mono">{c.totalCreditos}</td>
                  <td>{c.mensagem}</td>
                  <td className="mono">{new Date(c.dataNotificacao).toLocaleString('pt-BR')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
