package model;

public class Usuario {

    private String login;
    private String senha;
    private Cargo cargo;

    public Usuario(String login, String senha, Cargo cargo) {
        this.login = login;
        this.senha = senha;
        this.cargo = cargo;
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}