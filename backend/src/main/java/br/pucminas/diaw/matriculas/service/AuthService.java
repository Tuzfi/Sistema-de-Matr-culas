package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.model.Usuario;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public Usuario login(String login, String senha) {
        throw new UnsupportedOperationException("Stub: será implementado na etapa de Autenticação.");
    }

    public Usuario validarSessao(String token) {
        throw new UnsupportedOperationException("Stub: será implementado na etapa de Autenticação.");
    }
}
