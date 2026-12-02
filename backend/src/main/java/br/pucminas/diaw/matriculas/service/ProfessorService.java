package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.DisciplinaDetalheDto;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.UsuarioResumoDto;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.Aluno;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProfessorService {

    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;

    public ProfessorService(
            DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository
    ) {
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
    }

    public List<DisciplinaDetalheDto> listarDisciplinasProfessor(String professorId) {
        String professorNome = usuarioRepository.findById(professorId)
                .map(Usuario::getNome)
                .orElse("Professor");

        Map<String, String> cursosPorId = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));

        return disciplinaRepository.findByProfessorId(professorId).stream()
                .map(d -> new DisciplinaDetalheDto(
                        d.getId(),
                        d.getCodigo(),
                        d.getNome(),
                        d.getCreditos(),
                        d.getTipo(),
                        d.getStatus(),
                        d.getCursoId(),
                        cursosPorId.getOrDefault(d.getCursoId(), "Não definido"),
                        d.getProfessorId(),
                        professorNome,
                        d.getSemestre(),
                        d.getAlunosIds().size(),
                        d.getMaxAlunos()
                ))
                .toList();
    }

    public List<UsuarioResumoDto> listarAlunosDaDisciplina(String professorId, String disciplinaId) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada.", HttpStatus.NOT_FOUND));

        if (!disciplina.getProfessorId().equals(professorId)) {
            throw new RegraNegocioException("Você só pode consultar alunos das suas próprias disciplinas.", HttpStatus.FORBIDDEN);
        }

        return usuarioRepository.findAllById(disciplina.getAlunosIds()).stream()
                .map(u -> {
                    String matricula = u instanceof Aluno a ? a.getMatricula() : null;
                    String cursoId = u instanceof Aluno a ? a.getCursoId() : null;
                    return new UsuarioResumoDto(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), matricula, cursoId, null);
                })
                .toList();
    }
}
