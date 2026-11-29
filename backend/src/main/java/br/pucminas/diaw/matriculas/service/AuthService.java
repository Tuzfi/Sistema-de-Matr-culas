package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.dto.LoginResponse;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.Usuario;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import br.pucminas.diaw.matriculas.security.PasswordUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final Map<String, String> sessoes = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse login(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new RegraNegocioException("Usuário ou senha inválidos.", HttpStatus.UNAUTHORIZED));

        if (!PasswordUtil.verificar(senha, usuario.getSenhaHash())) {
            throw new RegraNegocioException("Usuário ou senha inválidos.", HttpStatus.UNAUTHORIZED);
        }

        String token = UUID.randomUUID().toString();
        sessoes.put(token, usuario.getId());

        return new LoginResponse(token, usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getPerfil());
    }

    public Usuario validarSessao(String authorizationHeader) {
        String token = extrairToken(authorizationHeader);
        String usuarioId = sessoes.get(token);
        if (usuarioId == null) {
            throw new RegraNegocioException("Sessão inválida ou expirada.", HttpStatus.UNAUTHORIZED);
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RegraNegocioException("Usuário da sessão não encontrado.", HttpStatus.UNAUTHORIZED));
    }

    public Usuario exigirPerfil(String authorizationHeader, PerfilUsuario... perfisPermitidos) {
        Usuario usuario = validarSessao(authorizationHeader);
        boolean permitido = Arrays.asList(perfisPermitidos).contains(usuario.getPerfil());
        if (!permitido) {
            throw new RegraNegocioException("Acesso negado para o perfil " + usuario.getPerfil() + ".", HttpStatus.FORBIDDEN);
        }
        return usuario;
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            sessoes.remove(authorizationHeader.substring(7).trim());
        }
    }

    private String extrairToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new RegraNegocioException("Token de autenticação ausente.", HttpStatus.UNAUTHORIZED);
        }
        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            throw new RegraNegocioException("Token de autenticação ausente.", HttpStatus.UNAUTHORIZED);
        }
        return token;
    }
}
