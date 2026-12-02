package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Matricula;
import br.pucminas.diaw.matriculas.model.StatusDisciplina;
import br.pucminas.diaw.matriculas.model.StatusMatricula;
import br.pucminas.diaw.matriculas.model.TipoDisciplina;
import br.pucminas.diaw.matriculas.repository.CurriculoSemestralRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.MatriculaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MatriculaServiceTest {

    private MatriculaRepository matriculaRepository;
    private DisciplinaRepository disciplinaRepository;
    private CurriculoSemestralRepository curriculoRepository;
    private SistemaCobrancasService cobrancasService;
    private MatriculaService matriculaService;

    @BeforeEach
    void setup() {
        matriculaRepository = Mockito.mock(MatriculaRepository.class);
        disciplinaRepository = Mockito.mock(DisciplinaRepository.class);
        curriculoRepository = Mockito.mock(CurriculoSemestralRepository.class);
        cobrancasService = Mockito.mock(SistemaCobrancasService.class);

        matriculaService = new MatriculaService(
                matriculaRepository,
                disciplinaRepository,
                curriculoRepository,
                cobrancasService
        );
    }

    @Test
    void deveMatricularENotificarCobranca() {
        CurriculoSemestral curriculo = new CurriculoSemestral("2026/2", true);
        Disciplina disc = new Disciplina("ESW01", "Web", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        disc.setId("d1");

        when(curriculoRepository.findBySemestre("2026/2")).thenReturn(Optional.of(curriculo));
        when(disciplinaRepository.findById("d1")).thenReturn(Optional.of(disc));
        when(matriculaRepository.findByAlunoIdAndDisciplinaIdAndStatus("a1", "d1", StatusMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByAlunoIdAndSemestreAndStatus("a1", "2026/2", StatusMatricula.ATIVA))
                .thenReturn(List.of());
        when(matriculaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Matricula result = matriculaService.matricularAluno("a1", "d1", "2026/2");

        assertEquals("a1", result.getAlunoId());
        assertEquals(1, disc.getAlunosIds().size());
        verify(cobrancasService).notificarInscricao(eq("a1"), eq("2026/2"), any(), Mockito.anyInt(), any());
    }

    @Test
    void deveBloquearMaisDe4Obrigatorias() {
        CurriculoSemestral curriculo = new CurriculoSemestral("2026/2", true);
        Disciplina disc5 = new Disciplina("ESW05", "Testes", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        disc5.setId("d5");

        List<Matricula> quatroObrigatorias = List.of(
                new Matricula("a1", "d1", "2026/2", TipoDisciplina.OBRIGATORIA),
                new Matricula("a1", "d2", "2026/2", TipoDisciplina.OBRIGATORIA),
                new Matricula("a1", "d3", "2026/2", TipoDisciplina.OBRIGATORIA),
                new Matricula("a1", "d4", "2026/2", TipoDisciplina.OBRIGATORIA)
        );

        when(curriculoRepository.findBySemestre("2026/2")).thenReturn(Optional.of(curriculo));
        when(disciplinaRepository.findById("d5")).thenReturn(Optional.of(disc5));
        when(matriculaRepository.findByAlunoIdAndDisciplinaIdAndStatus("a1", "d5", StatusMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByAlunoIdAndSemestreAndStatus("a1", "2026/2", StatusMatricula.ATIVA))
                .thenReturn(quatroObrigatorias);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricularAluno("a1", "d5", "2026/2"));
    }

    @Test
    void deveBloquearMaisDe2Optativas() {
        CurriculoSemestral curriculo = new CurriculoSemestral("2026/2", true);
        Disciplina opt3 = new Disciplina("OPT03", "Segurança", 2, TipoDisciplina.OPTATIVA, "c1", "p1", "2026/2");
        opt3.setId("o3");

        List<Matricula> duasOptativas = List.of(
                new Matricula("a1", "o1", "2026/2", TipoDisciplina.OPTATIVA),
                new Matricula("a1", "o2", "2026/2", TipoDisciplina.OPTATIVA)
        );

        when(curriculoRepository.findBySemestre("2026/2")).thenReturn(Optional.of(curriculo));
        when(disciplinaRepository.findById("o3")).thenReturn(Optional.of(opt3));
        when(matriculaRepository.findByAlunoIdAndDisciplinaIdAndStatus("a1", "o3", StatusMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByAlunoIdAndSemestreAndStatus("a1", "2026/2", StatusMatricula.ATIVA))
                .thenReturn(duasOptativas);

        assertThrows(RegraNegocioException.class,
                () -> matriculaService.matricularAluno("a1", "o3", "2026/2"));
    }

    @Test
    void deveEncerrarDisciplinaAoAtingir60Alunos() {
        Disciplina disc = new Disciplina("ESW01", "Web", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        List<String> inscritos = new ArrayList<>();
        for (int i = 1; i <= 59; i++) {
            inscritos.add("aluno" + i);
        }
        disc.setAlunosIds(inscritos);

        disc.inscreverAluno("aluno60");

        assertEquals(60, disc.getAlunosIds().size());
        assertEquals(StatusDisciplina.ENCERRADA, disc.getStatus());
    }

    @Test
    void deveAvaliarAtivacaoMinimaDe3Alunos() {
        Disciplina com2 = new Disciplina("ESW01", "Web", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        com2.setAlunosIds(new ArrayList<>(List.of("a1", "a2")));
        com2.avaliarAtivacaoAoEncerrar();

        Disciplina com3 = new Disciplina("ESW02", "Arq", 4, TipoDisciplina.OBRIGATORIA, "c1", "p1", "2026/2");
        com3.setAlunosIds(new ArrayList<>(List.of("a1", "a2", "a3")));
        com3.avaliarAtivacaoAoEncerrar();

        assertEquals(StatusDisciplina.CANCELADA, com2.getStatus());
        assertEquals(StatusDisciplina.ATIVA, com3.getStatus());
    }
}
