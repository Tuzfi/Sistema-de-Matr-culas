package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.model.Matricula;
import br.pucminas.diaw.matriculas.model.StatusMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, StatusMatricula status);
    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
    Optional<Matricula> findByAlunoIdAndDisciplinaIdAndStatus(String alunoId, String disciplinaId, StatusMatricula status);
}
