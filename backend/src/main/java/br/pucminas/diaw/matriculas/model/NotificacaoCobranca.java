package br.pucminas.diaw.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "notificacoes_cobranca")
public class NotificacaoCobranca {

    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private List<String> disciplinasIds = new ArrayList<>();
    private LocalDateTime dataNotificacao = LocalDateTime.now();
    private String mensagem;

    public NotificacaoCobranca() {
    }

    public NotificacaoCobranca(String alunoId, String semestre, List<String> disciplinasIds, String mensagem) {
        this.alunoId = alunoId;
        this.semestre = semestre;
        this.disciplinasIds = disciplinasIds;
        this.mensagem = mensagem;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public List<String> getDisciplinasIds() {
        return disciplinasIds;
    }

    public void setDisciplinasIds(List<String> disciplinasIds) {
        this.disciplinasIds = disciplinasIds;
    }

    public LocalDateTime getDataNotificacao() {
        return dataNotificacao;
    }

    public void setDataNotificacao(LocalDateTime dataNotificacao) {
        this.dataNotificacao = dataNotificacao;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
