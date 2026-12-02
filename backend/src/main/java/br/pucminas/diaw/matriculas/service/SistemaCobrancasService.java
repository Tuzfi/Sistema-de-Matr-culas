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

    public NotificacaoCobranca notificarInscricao(
            String alunoId,
            String semestre,
            List<String> disciplinasIds,
            int totalCreditos,
            List<String> codigosDisciplinas
    ) {
        String resumoCodigos = codigosDisciplinas.isEmpty() ? "nenhuma" : String.join(", ", codigosDisciplinas);
        String mensagem = String.format(
                "Semestre %s: %d disciplina(s) (%s) — %d crédito(s) para cobrança.",
                semestre,
                disciplinasIds.size(),
                resumoCodigos,
                totalCreditos
        );
        NotificacaoCobranca notificacao = new NotificacaoCobranca(
                alunoId, semestre, disciplinasIds, totalCreditos, mensagem
        );
        NotificacaoCobranca salva = notificacaoRepository.save(notificacao);
        log.info("[Sistema de Cobranças] Aluno={} | {}", alunoId, mensagem);
        return salva;
    }

    public List<NotificacaoCobranca> listarPorAluno(String alunoId) {
        return notificacaoRepository.findByAlunoId(alunoId);
    }

    public List<NotificacaoCobranca> listarTodas() {
        return notificacaoRepository.findAll();
    }
}
