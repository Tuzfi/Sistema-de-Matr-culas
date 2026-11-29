package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.model.Aluno;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Professor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SecretariaService {

    public Curso criarCurso(Curso curso) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public List<Curso> listarCursos() {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public Disciplina criarDisciplina(Disciplina disciplina) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public List<Disciplina> listarDisciplinas(String semestre) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public Professor cadastrarProfessor(Professor professor, String senhaPura) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public Aluno cadastrarAluno(Aluno aluno, String senhaPura) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public CurriculoSemestral gerarCurriculoSemestral(String semestre, List<String> disciplinaIds) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public CurriculoSemestral abrirPeriodoMatricula(String semestre) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public CurriculoSemestral encerrarPeriodoMatricula(String semestre) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }
}
