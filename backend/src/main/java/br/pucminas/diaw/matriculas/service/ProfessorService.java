package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Usuario;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    public List<Disciplina> listarDisciplinasProfessor(String professorId) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }

    public List<Usuario> listarAlunosDaDisciplina(String professorId, String disciplinaId) {
        throw new UnsupportedOperationException("Stub: será implementado no protótipo.");
    }
}
