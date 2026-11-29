package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.LoginRequest;
import br.pucminas.diaw.matriculas.dto.LoginResponse;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.login(), request.senha()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        authService.logout(authHeader);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Usuario usuario = authService.validarSessao(authHeader);
        String token = authHeader.substring(7).trim();
        return ResponseEntity.ok(new LoginResponse(token, usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getPerfil()));
    }
}
