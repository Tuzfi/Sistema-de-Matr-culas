package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.AcademicoDtos.DisciplinaDetalheDto;
import br.pucminas.diaw.matriculas.dto.AcademicoDtos.UsuarioResumoDto;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.service.AuthService;
import br.pucminas.diaw.matriculas.service.ProfessorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final ProfessorService professorService;
    private final AuthService authService;

    public ProfessorController(ProfessorService professorService, AuthService authService) {
        this.professorService = professorService;
        this.authService = authService;
    }

    @GetMapping("/disciplinas")
    public ResponseEntity<List<DisciplinaDetalheDto>> listarMinhasDisciplinas(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Usuario professor = authService.exigirPerfil(authHeader, PerfilUsuario.PROFESSOR);
        return ResponseEntity.ok(professorService.listarDisciplinasProfessor(professor.getId()));
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public ResponseEntity<List<UsuarioResumoDto>> listarAlunosDaDisciplina(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        Usuario professor = authService.exigirPerfil(authHeader, PerfilUsuario.PROFESSOR);
        return ResponseEntity.ok(professorService.listarAlunosDaDisciplina(professor.getId(), id));
    }
}
