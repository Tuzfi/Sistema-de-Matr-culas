package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findBySemestre(String semestre);
    List<Disciplina> findByProfessorId(String professorId);
    List<Disciplina> findByCursoId(String cursoId);
}
