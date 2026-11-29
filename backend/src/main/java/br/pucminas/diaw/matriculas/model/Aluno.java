package br.pucminas.diaw.matriculas.model;

public class Aluno extends Usuario {

    private String matricula;
    private String cursoId;

    public Aluno() {
        setPerfil(PerfilUsuario.ALUNO);
    }

    public Aluno(String nome, String login, String senhaHash, String matricula, String cursoId) {
        super(nome, login, senhaHash, PerfilUsuario.ALUNO);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }
}
