package model;

public class Professor extends Pessoa {

    private int id;
    private String login;
    private String especialidade;
    private String horariosAula;
    private String contato;
    private String caminhoFoto;

    public Professor() {
        super();
    }

    public Professor(String nome, String especialidade, String horariosAula, String contato) {
        super(nome);
        this.especialidade = especialidade;
        this.horariosAula = horariosAula;
        this.contato = contato;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public String getHorariosAula() {
        return horariosAula;
    }

    public void setHorariosAula(String horariosAula) {
        this.horariosAula = horariosAula;
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato) {
        this.contato = contato;
    }

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }


    @Override
    public String getDetalhes() {
        return "Professor: " + getNome() + " (Especialidade: " + getEspecialidade() + ")";
    }
}