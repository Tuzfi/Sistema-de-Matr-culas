package br.pucminas.diaw.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "curriculos")
public class CurriculoSemestral {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semestre;

    private boolean periodoAberto = true;
    private List<String> disciplinaIds = new ArrayList<>();

    public CurriculoSemestral() {
    }

    public CurriculoSemestral(String semestre, boolean periodoAberto) {
        this.semestre = semestre;
        this.periodoAberto = periodoAberto;
    }

    public void abrirPeriodo() {
        this.periodoAberto = true;
    }

    public void encerrarPeriodo() {
        this.periodoAberto = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public boolean isPeriodoAberto() {
        return periodoAberto;
    }

    public void setPeriodoAberto(boolean periodoAberto) {
        this.periodoAberto = periodoAberto;
    }

    public List<String> getDisciplinaIds() {
        return disciplinaIds;
    }

    public void setDisciplinaIds(List<String> disciplinaIds) {
        this.disciplinaIds = disciplinaIds;
    }
}
