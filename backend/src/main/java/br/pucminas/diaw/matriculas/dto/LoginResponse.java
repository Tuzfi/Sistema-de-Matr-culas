package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.model.PerfilUsuario;

public record LoginResponse(
        String token,
        String id,
        String nome,
        String login,
        PerfilUsuario perfil
) {
}
