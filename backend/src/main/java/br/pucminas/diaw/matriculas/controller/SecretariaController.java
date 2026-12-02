package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.AtualizarUsuarioRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CadastrarAlunoRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CadastrarProfessorRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CriarCursoRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.CriarDisciplinaRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.DisciplinaDetalheDto;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.GerarCurriculoRequest;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.UsuarioResumoDto;
import br.pucminas.diaw.matriculas.model.Aluno;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.NotificacaoCobranca;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Professor;
import br.pucminas.diaw.matriculas.service.AuthService;
import br.pucminas.diaw.matriculas.service.SecretariaService;
import br.pucminas.diaw.matriculas.service.SistemaCobrancasService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final SecretariaService secretariaService;
    private final SistemaCobrancasService cobrancasService;
    private final AuthService authService;

    public SecretariaController(
            SecretariaService secretariaService,
            SistemaCobrancasService cobrancasService,
            AuthService authService
    ) {
        this.secretariaService = secretariaService;
        this.cobrancasService = cobrancasService;
        this.authService = authService;
    }

    @GetMapping("/cursos")
    public ResponseEntity<List<Curso>> listarCursos(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        authService.validarSessao(authHeader);
        return ResponseEntity.ok(secretariaService.listarCursos());
    }

    @PostMapping("/cursos")
    public ResponseEntity<Curso> criarCurso(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CriarCursoRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        Curso curso = new Curso(request.nome(), request.creditos());
        return ResponseEntity.status(HttpStatus.CREATED).body(secretariaService.criarCurso(curso));
    }

    @GetMapping("/disciplinas")
    public ResponseEntity<List<DisciplinaDetalheDto>> listarDisciplinas(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String semestre
    ) {
        authService.validarSessao(authHeader);
        return ResponseEntity.ok(secretariaService.listarDisciplinas(semestre));
    }

    @PostMapping("/disciplinas")
    public ResponseEntity<Disciplina> criarDisciplina(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CriarDisciplinaRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        Disciplina disciplina = new Disciplina(
                request.codigo(),
                request.nome(),
                request.creditos(),
                request.tipo(),
                request.cursoId(),
                request.professorId(),
                request.semestre()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(secretariaService.criarDisciplina(disciplina));
    }

    @GetMapping("/professores")
    public ResponseEntity<List<UsuarioResumoDto>> listarProfessores(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.listarPorPerfil(PerfilUsuario.PROFESSOR));
    }

    @PostMapping("/professores")
    public ResponseEntity<UsuarioResumoDto> cadastrarProfessor(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CadastrarProfessorRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        Professor professor = new Professor(request.nome(), request.login(), null, request.departamento());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(secretariaService.cadastrarProfessor(professor, request.senha()));
    }

    @GetMapping("/alunos")
    public ResponseEntity<List<UsuarioResumoDto>> listarAlunos(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.listarPorPerfil(PerfilUsuario.ALUNO));
    }

    @PostMapping("/alunos")
    public ResponseEntity<UsuarioResumoDto> cadastrarAluno(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CadastrarAlunoRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        Aluno aluno = new Aluno(request.nome(), request.login(), null, request.matricula(), request.cursoId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(secretariaService.cadastrarAluno(aluno, request.senha()));
    }

    @GetMapping("/curriculos")
    public ResponseEntity<CurriculoSemestral> buscarCurriculo(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "2026/2") String semestre
    ) {
        authService.validarSessao(authHeader);
        return ResponseEntity.ok(secretariaService.buscarCurriculo(semestre));
    }

    @PostMapping("/curriculos")
    public ResponseEntity<CurriculoSemestral> gerarCurriculo(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody GerarCurriculoRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(secretariaService.gerarCurriculoSemestral(request.semestre(), request.disciplinaIds()));
    }

    @PostMapping("/curriculos/abrir")
    public ResponseEntity<CurriculoSemestral> abrirPeriodo(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "2026/2") String semestre
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.abrirPeriodoMatricula(semestre));
    }

    @PostMapping("/curriculos/encerrar")
    public ResponseEntity<CurriculoSemestral> encerrarPeriodo(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "2026/2") String semestre
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.encerrarPeriodoMatricula(semestre));
    }

    @GetMapping("/curriculos/todos")
    public ResponseEntity<List<CurriculoSemestral>> listarCurriculos(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        authService.validarSessao(authHeader);
        return ResponseEntity.ok(secretariaService.listarCurriculos());
    }

    @PutMapping("/cursos/{id}")
    public ResponseEntity<Curso> atualizarCurso(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @Valid @RequestBody CriarCursoRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.atualizarCurso(id, request));
    }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<Void> excluirCurso(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        secretariaService.excluirCurso(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/disciplinas/{id}")
    public ResponseEntity<Disciplina> atualizarDisciplina(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @Valid @RequestBody CriarDisciplinaRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.atualizarDisciplina(id, request));
    }

    @DeleteMapping("/disciplinas/{id}")
    public ResponseEntity<Void> excluirDisciplina(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        secretariaService.excluirDisciplina(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResumoDto> atualizarUsuario(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @Valid @RequestBody AtualizarUsuarioRequest request
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(secretariaService.atualizarUsuario(id, request));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> excluirUsuario(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        secretariaService.excluirUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cobrancas")
    public ResponseEntity<List<NotificacaoCobranca>> listarCobrancas(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        authService.exigirPerfil(authHeader, PerfilUsuario.SECRETARIA);
        return ResponseEntity.ok(cobrancasService.listarTodas());
    }
}
