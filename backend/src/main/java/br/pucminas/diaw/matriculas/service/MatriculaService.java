package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.MatriculaDetalheDto;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Matricula;
import br.pucminas.diaw.matriculas.model.StatusMatricula;
import br.pucminas.diaw.matriculas.model.TipoDisciplina;
import br.pucminas.diaw.matriculas.repository.CurriculoSemestralRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.MatriculaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MatriculaService {

    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoSemestralRepository curriculoRepository;
    private final SistemaCobrancasService cobrancasService;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            DisciplinaRepository disciplinaRepository,
            CurriculoSemestralRepository curriculoRepository,
            SistemaCobrancasService cobrancasService
    ) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.cobrancasService = cobrancasService;
    }

    public Matricula matricularAluno(String alunoId, String disciplinaId, String semestre) {
        validarPeriodoAberto(semestre);

        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada.", HttpStatus.NOT_FOUND));

        if (!semestre.equals(disciplina.getSemestre())) {
            throw new RegraNegocioException("Disciplina não pertence ao semestre informado.");
        }

        if (!disciplina.temVaga()) {
            throw new RegraNegocioException("Inscrições encerradas: disciplina atingiu o limite máximo de 60 alunos ou não está aberta.");
        }

        if (matriculaRepository.findByAlunoIdAndDisciplinaIdAndStatus(alunoId, disciplinaId, StatusMatricula.ATIVA).isPresent()) {
            throw new RegraNegocioException("Aluno já está matriculado nesta disciplina.");
        }

        List<Matricula> matriculasAtivas = matriculaRepository.findByAlunoIdAndSemestreAndStatus(
                alunoId, semestre, StatusMatricula.ATIVA
        );

        long qtdMesmoTipo = matriculasAtivas.stream()
                .filter(m -> m.getTipo() == disciplina.getTipo())
                .count();

        if (disciplina.getTipo() == TipoDisciplina.OBRIGATORIA && qtdMesmoTipo >= MAX_OBRIGATORIAS) {
            throw new RegraNegocioException("Limite atingido: máximo de 4 disciplinas obrigatórias (1ª opção).");
        }
        if (disciplina.getTipo() == TipoDisciplina.OPTATIVA && qtdMesmoTipo >= MAX_OPTATIVAS) {
            throw new RegraNegocioException("Limite atingido: máximo de 2 disciplinas optativas (alternativas).");
        }

        disciplina.inscreverAluno(alunoId);
        disciplinaRepository.save(disciplina);

        Matricula matricula = new Matricula(alunoId, disciplinaId, semestre, disciplina.getTipo());
        Matricula salva = matriculaRepository.save(matricula);

        notificarCobrancaSemestre(alunoId, semestre);
        return salva;
    }

    public void cancelarMatricula(String alunoId, String matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RegraNegocioException("Matrícula não encontrada.", HttpStatus.NOT_FOUND));

        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new RegraNegocioException("Você não tem permissão para cancelar esta matrícula.", HttpStatus.FORBIDDEN);
        }
        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new RegraNegocioException("Esta matrícula já foi cancelada.");
        }

        validarPeriodoAberto(matricula.getSemestre());

        matricula.cancelar();
        matriculaRepository.save(matricula);

        disciplinaRepository.findById(matricula.getDisciplinaId()).ifPresent(disciplina -> {
            disciplina.removerAluno(alunoId);
            disciplinaRepository.save(disciplina);
        });

        notificarCobrancaSemestre(alunoId, matricula.getSemestre());
    }

    public List<MatriculaDetalheDto> listarMatriculasAluno(String alunoId, String semestre) {
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdAndSemestreAndStatus(
                alunoId, semestre, StatusMatricula.ATIVA
        );
        Map<String, Disciplina> disciplinasPorId = disciplinaRepository.findBySemestre(semestre).stream()
                .collect(Collectors.toMap(Disciplina::getId, d -> d, (a, b) -> a));

        return matriculas.stream()
                .map(m -> {
                    Disciplina d = disciplinasPorId.get(m.getDisciplinaId());
                    return new MatriculaDetalheDto(
                            m.getId(),
                            m.getDisciplinaId(),
                            d != null ? d.getCodigo() : "-",
                            d != null ? d.getNome() : "Disciplina removida",
                            m.getSemestre(),
                            m.getTipo(),
                            m.getStatus(),
                            m.getDataMatricula()
                    );
                })
                .toList();
    }

    private void validarPeriodoAberto(String semestre) {
        CurriculoSemestral curriculo = curriculoRepository.findBySemestre(semestre)
                .orElseThrow(() -> new RegraNegocioException("Currículo não encontrado para o semestre " + semestre + ".", HttpStatus.NOT_FOUND));
        if (!curriculo.isPeriodoAberto()) {
            throw new RegraNegocioException("O período de matrículas para " + semestre + " está encerrado.");
        }
    }

    private void notificarCobrancaSemestre(String alunoId, String semestre) {
        List<String> disciplinasIds = matriculaRepository
                .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.ATIVA)
                .stream()
                .map(Matricula::getDisciplinaId)
                .toList();

        List<String> codigos = new java.util.ArrayList<>();
        int totalCreditos = 0;
        for (Disciplina d : disciplinaRepository.findAllById(disciplinasIds)) {
            codigos.add(d.getCodigo());
            totalCreditos += d.getCreditos();
        }
        cobrancasService.notificarInscricao(alunoId, semestre, disciplinasIds, totalCreditos, codigos);
    }
}
