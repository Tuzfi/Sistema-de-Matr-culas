package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CriarCursoRequest;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.StatusDisciplina;
import br.pucminas.diaw.matriculas.model.TipoDisciplina;
import br.pucminas.diaw.matriculas.repository.CurriculoSemestralRepository;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class SecretariaServiceTest {

    private CursoRepository cursoRepository;
    private DisciplinaRepository disciplinaRepository;
    private UsuarioRepository usuarioRepository;
    private CurriculoSemestralRepository curriculoRepository;
    private SecretariaService secretariaService;

    @BeforeEach
    void setup() {
        cursoRepository = Mockito.mock(CursoRepository.class);
        disciplinaRepository = Mockito.mock(DisciplinaRepository.class);
        usuarioRepository = Mockito.mock(UsuarioRepository.class);
        curriculoRepository = Mockito.mock(CurriculoSemestralRepository.class);
        secretariaService = new SecretariaService(
                cursoRepository, disciplinaRepository, usuarioRepository, curriculoRepository
        );
    }

    @Test
    void deveAtualizarCursoExistente() {
        Curso curso = new Curso("Engenharia", 200);
        curso.setId("c1");
        when(cursoRepository.findById("c1")).thenReturn(Optional.of(curso));
        when(cursoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Curso atualizado = secretariaService.atualizarCurso("c1", new CriarCursoRequest("Engenharia de Software", 240));

        assertEquals("Engenharia de Software", atualizado.getNome());
        assertEquals(240, atualizado.getCreditos());
    }

    @Test
    void deveImpedirExclusaoDeCursoComDisciplinas() {
        when(cursoRepository.existsById("c1")).thenReturn(true);
        when(disciplinaRepository.findByCursoId("c1"))
                .thenReturn(List.of(new Disciplina("ESW01", "Web", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2")));

        assertThrows(RegraNegocioException.class, () -> secretariaService.excluirCurso("c1"));
    }

    @Test
    void deveEncerrarPeriodoEAtualizarStatusDasDisciplinas() {
        CurriculoSemestral curriculo = new CurriculoSemestral("2026/2", true);
        Disciplina poucos = new Disciplina("ESW01", "Web", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        poucos.setAlunosIds(new ArrayList<>(List.of("a1", "a2")));
        Disciplina suficientes = new Disciplina("ESW02", "Arq", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        suficientes.setAlunosIds(new ArrayList<>(List.of("a1", "a2", "a3")));

        when(curriculoRepository.findBySemestre("2026/2")).thenReturn(Optional.of(curriculo));
        when(disciplinaRepository.findBySemestre("2026/2")).thenReturn(List.of(poucos, suficientes));
        when(curriculoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CurriculoSemestral encerrado = secretariaService.encerrarPeriodoMatricula("2026/2");

        assertFalse(encerrado.isPeriodoAberto());
        assertEquals(StatusDisciplina.CANCELADA, poucos.getStatus());
        assertEquals(StatusDisciplina.ATIVA, suficientes.getStatus());
    }
}
