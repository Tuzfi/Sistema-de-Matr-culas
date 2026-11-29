package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.model.NotificacaoCobranca;
import br.pucminas.diaw.matriculas.repository.NotificacaoCobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SistemaCobrancasService {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasService.class);
    private final NotificacaoCobrancaRepository notificacaoRepository;

    public SistemaCobrancasService(NotificacaoCobrancaRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public NotificacaoCobranca notificarInscricao(String alunoId, String semestre, List<String> disciplinasIds) {
        String mensagem = String.format(
                "Cobrança atualizada para o semestre %s: %d disciplina(s) ativa(s).",
                semestre,
                disciplinasIds.size()
        );
        NotificacaoCobranca notificacao = new NotificacaoCobranca(alunoId, semestre, disciplinasIds, mensagem);
        NotificacaoCobranca salva = notificacaoRepository.save(notificacao);
        log.info("[Sistema de Cobranças] Aluno={} | Semestre={} | Disciplinas={}", alunoId, semestre, disciplinasIds.size());
        return salva;
    }

    public List<NotificacaoCobranca> listarPorAluno(String alunoId) {
        return notificacaoRepository.findByAlunoId(alunoId);
    }
}
