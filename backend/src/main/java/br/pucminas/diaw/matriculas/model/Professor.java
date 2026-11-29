package br.pucminas.diaw.matriculas.model;

public class Professor extends Usuario {

    private String departamento;

    public Professor() {
        setPerfil(PerfilUsuario.PROFESSOR);
    }

    public Professor(String nome, String login, String senhaHash, String departamento) {
        super(nome, login, senhaHash, PerfilUsuario.PROFESSOR);
        this.departamento = departamento;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }
}
