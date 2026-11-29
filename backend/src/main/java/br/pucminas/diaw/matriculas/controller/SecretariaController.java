package br.pucminas.diaw.matriculas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    @GetMapping("/cursos")
    public ResponseEntity<Void> listarCursos() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/cursos")
    public ResponseEntity<Void> criarCurso() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/disciplinas")
    public ResponseEntity<Void> listarDisciplinas() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/disciplinas")
    public ResponseEntity<Void> criarDisciplina() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/curriculos/encerrar")
    public ResponseEntity<Void> encerrarPeriodo() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
