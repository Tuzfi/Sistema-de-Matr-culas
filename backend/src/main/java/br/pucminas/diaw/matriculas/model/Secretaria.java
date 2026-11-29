package br.pucminas.diaw.matriculas.model;

public class Secretaria extends Usuario {

    private String setor;

    public Secretaria() {
        setPerfil(PerfilUsuario.SECRETARIA);
    }

    public Secretaria(String nome, String login, String senhaHash, String setor) {
        super(nome, login, senhaHash, PerfilUsuario.SECRETARIA);
        this.setor = setor;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }
}
