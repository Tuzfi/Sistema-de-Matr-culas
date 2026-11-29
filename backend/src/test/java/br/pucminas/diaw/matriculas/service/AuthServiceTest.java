package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.LoginResponse;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import br.pucminas.diaw.matriculas.security.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UsuarioRepository usuarioRepository;
    private AuthService authService;

    @BeforeEach
    void setup() {
        usuarioRepository = Mockito.mock(UsuarioRepository.class);
        authService = new AuthService(usuarioRepository);
    }

    @Test
    void deveAutenticarUsuarioComSenhaValida() {
        Usuario aluno = new Usuario("Ana Souza", "ana.aluno", PasswordUtil.gerarHash("123456"), PerfilUsuario.ALUNO);
        aluno.setId("u1");
        when(usuarioRepository.findByLogin("ana.aluno")).thenReturn(Optional.of(aluno));
        when(usuarioRepository.findById("u1")).thenReturn(Optional.of(aluno));

        LoginResponse response = authService.login("ana.aluno", "123456");

        assertNotNull(response.token());
        assertEquals(PerfilUsuario.ALUNO, response.perfil());
        assertEquals("Ana Souza", authService.validarSessao("Bearer " + response.token()).getNome());
    }

    @Test
    void deveRecusarSenhaInvalida() {
        Usuario prof = new Usuario("Carlos Lima", "carlos.prof", PasswordUtil.gerarHash("senhaCorreta"), PerfilUsuario.PROFESSOR);
        prof.setId("u2");
        when(usuarioRepository.findByLogin("carlos.prof")).thenReturn(Optional.of(prof));

        assertThrows(RegraNegocioException.class, () -> authService.login("carlos.prof", "errada"));
    }

    @Test
    void deveBloquearPerfilNaoAutorizado() {
        Usuario aluno = new Usuario("Ana Souza", "ana.aluno", PasswordUtil.gerarHash("123456"), PerfilUsuario.ALUNO);
        aluno.setId("u1");
        when(usuarioRepository.findByLogin("ana.aluno")).thenReturn(Optional.of(aluno));
        when(usuarioRepository.findById("u1")).thenReturn(Optional.of(aluno));

        LoginResponse response = authService.login("ana.aluno", "123456");

        assertThrows(RegraNegocioException.class,
                () -> authService.exigirPerfil("Bearer " + response.token(), PerfilUsuario.SECRETARIA));
    }
}
