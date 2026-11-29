package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.MatriculaDetalheDto;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.MatricularRequest;
import br.pucminas.diaw.matriculas.model.Matricula;
import br.pucminas.diaw.matriculas.model.NotificacaoCobranca;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.service.AuthService;
import br.pucminas.diaw.matriculas.service.MatriculaService;
import br.pucminas.diaw.matriculas.service.SistemaCobrancasService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final SistemaCobrancasService cobrancasService;
    private final AuthService authService;

    public MatriculaController(
            MatriculaService matriculaService,
            SistemaCobrancasService cobrancasService,
            AuthService authService
    ) {
        this.matriculaService = matriculaService;
        this.cobrancasService = cobrancasService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<MatriculaDetalheDto>> listarMinhasMatriculas(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "2026/2") String semestre
    ) {
        Usuario aluno = authService.exigirPerfil(authHeader, PerfilUsuario.ALUNO);
        return ResponseEntity.ok(matriculaService.listarMatriculasAluno(aluno.getId(), semestre));
    }

    @PostMapping
    public ResponseEntity<Matricula> matricular(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody MatricularRequest request
    ) {
        Usuario aluno = authService.exigirPerfil(authHeader, PerfilUsuario.ALUNO);
        Matricula matricula = matriculaService.matricularAluno(
                aluno.getId(),
                request.disciplinaId(),
                request.semestre()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(matricula);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        Usuario aluno = authService.exigirPerfil(authHeader, PerfilUsuario.ALUNO);
        matriculaService.cancelarMatricula(aluno.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cobrancas")
    public ResponseEntity<List<NotificacaoCobranca>> listarMinhasCobrancas(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Usuario aluno = authService.exigirPerfil(authHeader, PerfilUsuario.ALUNO);
        return ResponseEntity.ok(cobrancasService.listarPorAluno(aluno.getId()));
    }
}
