package br.pucminas.diaw.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O usuário é obrigatório.") String login,
        @NotBlank(message = "A senha é obrigatória.") String senha
) {
}
