package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.model.Matricula;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatriculaService {

    public Matricula matricularAluno(String alunoId, String disciplinaId, String semestre) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public void cancelarMatricula(String alunoId, String matriculaId) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public List<Matricula> listarMatriculasAluno(String alunoId, String semestre) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }
}
