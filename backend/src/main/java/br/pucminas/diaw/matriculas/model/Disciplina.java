package br.pucminas.diaw.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "disciplinas")
public class Disciplina {

    public static final int MAX_ALUNOS_PADRAO = 60;
    public static final int MIN_ALUNOS_ATIVACAO = 3;

    @Id
    private String id;
    private String codigo;
    private String nome;
    private int creditos;
    private TipoDisciplina tipo;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
    private String cursoId;
    private String professorId;
    private String semestre;
    private int maxAlunos = MAX_ALUNOS_PADRAO;
    private List<String> alunosIds = new ArrayList<>();

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, int creditos, TipoDisciplina tipo, String cursoId, String professorId, String semestre) {
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.tipo = tipo;
        this.cursoId = cursoId;
        this.professorId = professorId;
        this.semestre = semestre;
    }

    public boolean temVaga() {
        return alunosIds.size() < maxAlunos && status == StatusDisciplina.ABERTA;
    }

    public void inscreverAluno(String alunoId) {
        if (!alunosIds.contains(alunoId)) {
            alunosIds.add(alunoId);
        }
        if (alunosIds.size() >= maxAlunos) {
            this.status = StatusDisciplina.ENCERRADA;
        }
    }

    public void removerAluno(String alunoId) {
        alunosIds.remove(alunoId);
        if (this.status == StatusDisciplina.ENCERRADA && alunosIds.size() < maxAlunos) {
            this.status = StatusDisciplina.ABERTA;
        }
    }

    public void avaliarAtivacaoAoEncerrar() {
        if (alunosIds.size() >= MIN_ALUNOS_ATIVACAO) {
            this.status = StatusDisciplina.ATIVA;
        } else {
            this.status = StatusDisciplina.CANCELADA;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public TipoDisciplina getTipo() {
        return tipo;
    }

    public void setTipo(TipoDisciplina tipo) {
        this.tipo = tipo;
    }

    public StatusDisciplina getStatus() {
        return status;
    }

    public void setStatus(StatusDisciplina status) {
        this.status = status;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public int getMaxAlunos() {
        return maxAlunos;
    }

    public void setMaxAlunos(int maxAlunos) {
        this.maxAlunos = maxAlunos;
    }

    public List<String> getAlunosIds() {
        return alunosIds;
    }

    public void setAlunosIds(List<String> alunosIds) {
        this.alunosIds = alunosIds;
    }
}
