package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CurriculoSemestralRepository extends MongoRepository<CurriculoSemestral, String> {
    Optional<CurriculoSemestral> findBySemestre(String semestre);
}
