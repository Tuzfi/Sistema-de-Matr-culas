package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.AtualizarUsuarioRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CriarCursoRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CriarDisciplinaRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.DisciplinaDetalheDto;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.UsuarioResumoDto;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.Aluno;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Professor;
import br.pucminas.diaw.matriculas.model.StatusDisciplina;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.repository.CurriculoSemestralRepository;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import br.pucminas.diaw.matriculas.security.PasswordUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SecretariaService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CurriculoSemestralRepository curriculoRepository;

    public SecretariaService(
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository,
            CurriculoSemestralRepository curriculoRepository
    ) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.curriculoRepository = curriculoRepository;
    }

    public Curso criarCurso(Curso curso) {
        return cursoRepository.save(curso);
    }

    public List<Curso> listarCursos() {
        return cursoRepository.findAll();
    }

    public Curso atualizarCurso(String id, CriarCursoRequest request) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND));
        curso.setNome(request.nome());
        curso.setCreditos(request.creditos());
        return cursoRepository.save(curso);
    }

    public void excluirCurso(String id) {
        if (!cursoRepository.existsById(id)) {
            throw new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND);
        }
        if (!disciplinaRepository.findByCursoId(id).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir curso com disciplinas vinculadas.");
        }
        cursoRepository.deleteById(id);
    }

    public Disciplina criarDisciplina(Disciplina disciplina) {
        Curso curso = cursoRepository.findById(disciplina.getCursoId())
                .orElseThrow(() -> new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND));

        Usuario professor = usuarioRepository.findById(disciplina.getProfessorId())
                .orElseThrow(() -> new RegraNegocioException("Professor não encontrado.", HttpStatus.NOT_FOUND));
        if (!professor.validarPerfil(PerfilUsuario.PROFESSOR)) {
            throw new RegraNegocioException("Usuário informado não possui perfil de professor.");
        }

        Disciplina salva = disciplinaRepository.save(disciplina);
        curso.adicionarDisciplina(salva.getId());
        cursoRepository.save(curso);

        curriculoRepository.findBySemestre(salva.getSemestre()).ifPresent(curriculo -> {
            if (!curriculo.getDisciplinaIds().contains(salva.getId())) {
                curriculo.getDisciplinaIds().add(salva.getId());
                curriculoRepository.save(curriculo);
            }
        });

        return salva;
    }

    public Disciplina atualizarDisciplina(String id, CriarDisciplinaRequest request) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada.", HttpStatus.NOT_FOUND));
        if (!cursoRepository.existsById(request.cursoId())) {
            throw new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND);
        }
        Usuario professor = usuarioRepository.findById(request.professorId())
                .orElseThrow(() -> new RegraNegocioException("Professor não encontrado.", HttpStatus.NOT_FOUND));
        if (!professor.validarPerfil(PerfilUsuario.PROFESSOR)) {
            throw new RegraNegocioException("Usuário informado não possui perfil de professor.");
        }
        disciplina.setCodigo(request.codigo());
        disciplina.setNome(request.nome());
        disciplina.setCreditos(request.creditos());
        disciplina.setTipo(request.tipo());
        disciplina.setCursoId(request.cursoId());
        disciplina.setProfessorId(request.professorId());
        disciplina.setSemestre(request.semestre());
        return disciplinaRepository.save(disciplina);
    }

    public void excluirDisciplina(String id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada.", HttpStatus.NOT_FOUND));
        cursoRepository.findById(disciplina.getCursoId()).ifPresent(curso -> {
            curso.getDisciplinaIds().remove(id);
            cursoRepository.save(curso);
        });
        curriculoRepository.findBySemestre(disciplina.getSemestre()).ifPresent(curriculo -> {
            curriculo.getDisciplinaIds().remove(id);
            curriculoRepository.save(curriculo);
        });
        disciplinaRepository.deleteById(id);
    }

    public List<DisciplinaDetalheDto> listarDisciplinas(String semestre) {
        List<Disciplina> disciplinas = (semestre != null && !semestre.isBlank())
                ? disciplinaRepository.findBySemestre(semestre)
                : disciplinaRepository.findAll();

        Map<String, String> professoresPorId = usuarioRepository.findByPerfil(PerfilUsuario.PROFESSOR).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome, (a, b) -> a));

        Map<String, String> cursosPorId = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));

        return disciplinas.stream()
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
                        professoresPorId.getOrDefault(d.getProfessorId(), "Não definido"),
                        d.getSemestre(),
                        d.getAlunosIds().size(),
                        d.getMaxAlunos()
                ))
                .toList();
    }

    public UsuarioResumoDto cadastrarProfessor(Professor professor, String senhaPura) {
        garantirLoginUnico(professor.getLogin());
        professor.setSenhaHash(PasswordUtil.gerarHash(senhaPura));
        Usuario salvo = usuarioRepository.save(professor);
        return paraResumo(salvo);
    }

    public UsuarioResumoDto cadastrarAluno(Aluno aluno, String senhaPura) {
        garantirLoginUnico(aluno.getLogin());
        if (!cursoRepository.existsById(aluno.getCursoId())) {
            throw new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND);
        }
        aluno.setSenhaHash(PasswordUtil.gerarHash(senhaPura));
        Usuario salvo = usuarioRepository.save(aluno);
        return paraResumo(salvo);
    }

    public UsuarioResumoDto atualizarUsuario(String id, AtualizarUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado.", HttpStatus.NOT_FOUND));
        usuario.setNome(request.nome());
        if (usuario instanceof Professor professor && request.departamento() != null && !request.departamento().isBlank()) {
            professor.setDepartamento(request.departamento());
        } else if (usuario instanceof Aluno aluno) {
            if (request.matricula() != null && !request.matricula().isBlank()) {
                aluno.setMatricula(request.matricula());
            }
            if (request.cursoId() != null && !request.cursoId().isBlank()) {
                if (!cursoRepository.existsById(request.cursoId())) {
                    throw new RegraNegocioException("Curso não encontrado.", HttpStatus.NOT_FOUND);
                }
                aluno.setCursoId(request.cursoId());
            }
        }
        return paraResumo(usuarioRepository.save(usuario));
    }

    public void excluirUsuario(String id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado.", HttpStatus.NOT_FOUND));
        if (usuario.validarPerfil(PerfilUsuario.SECRETARIA)) {
            throw new RegraNegocioException("Não é permitido excluir conta da Secretaria.");
        }
        if (usuario.validarPerfil(PerfilUsuario.PROFESSOR) && !disciplinaRepository.findByProfessorId(id).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir professor vinculado a disciplinas.");
        }
        usuarioRepository.deleteById(id);
    }

    public List<CurriculoSemestral> listarCurriculos() {
        return curriculoRepository.findAll();
    }

    public List<UsuarioResumoDto> listarPorPerfil(PerfilUsuario perfil) {
        return usuarioRepository.findByPerfil(perfil).stream()
                .map(this::paraResumo)
                .toList();
    }

    public CurriculoSemestral gerarCurriculoSemestral(String semestre, List<String> disciplinaIds) {
        CurriculoSemestral curriculo = curriculoRepository.findBySemestre(semestre)
                .orElseGet(() -> new CurriculoSemestral(semestre, true));

        List<String> ids = disciplinaIds != null ? new ArrayList<>(disciplinaIds)
                : disciplinaRepository.findBySemestre(semestre).stream().map(Disciplina::getId).toList();
        curriculo.setDisciplinaIds(ids);
        return curriculoRepository.save(curriculo);
    }

    public CurriculoSemestral buscarCurriculo(String semestre) {
        return curriculoRepository.findBySemestre(semestre)
                .orElseThrow(() -> new RegraNegocioException("Currículo do semestre " + semestre + " não encontrado.", HttpStatus.NOT_FOUND));
    }

    public CurriculoSemestral abrirPeriodoMatricula(String semestre) {
        CurriculoSemestral curriculo = buscarCurriculo(semestre);
        curriculo.abrirPeriodo();

        List<Disciplina> disciplinas = disciplinaRepository.findBySemestre(semestre);
        for (Disciplina d : disciplinas) {
            if (d.getAlunosIds().size() < d.getMaxAlunos()) {
                d.setStatus(StatusDisciplina.ABERTA);
            } else {
                d.setStatus(StatusDisciplina.ENCERRADA);
            }
        }
        disciplinaRepository.saveAll(disciplinas);
        return curriculoRepository.save(curriculo);
    }

    public CurriculoSemestral encerrarPeriodoMatricula(String semestre) {
        CurriculoSemestral curriculo = buscarCurriculo(semestre);
        curriculo.encerrarPeriodo();

        List<Disciplina> disciplinas = disciplinaRepository.findBySemestre(semestre);
        for (Disciplina d : disciplinas) {
            d.avaliarAtivacaoAoEncerrar();
        }
        disciplinaRepository.saveAll(disciplinas);
        return curriculoRepository.save(curriculo);
    }

    private void garantirLoginUnico(String login) {
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário com o login informado.");
        }
    }

    private UsuarioResumoDto paraResumo(Usuario usuario) {
        String matricula = usuario instanceof Aluno a ? a.getMatricula() : null;
        String cursoId = usuario instanceof Aluno a ? a.getCursoId() : null;
        String departamento = usuario instanceof Professor p ? p.getDepartamento() : null;
        return new UsuarioResumoDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getLogin(),
                usuario.getPerfil(),
                matricula,
                cursoId,
                departamento
        );
    }
}
