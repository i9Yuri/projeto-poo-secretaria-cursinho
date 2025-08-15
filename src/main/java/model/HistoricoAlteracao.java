package model;

import java.time.LocalDate;

public class HistoricoAlteracao {

    private LocalDate dataAlteracao;
    private String disciplina;
    private double notaAntiga;
    private double notaNova;
    private String autorAlteracao;

    public HistoricoAlteracao(LocalDate dataAlteracao, String disciplina, double notaAntiga, double notaNova, String autorAlteracao) {
        this.dataAlteracao = dataAlteracao;
        this.disciplina = disciplina;
        this.notaAntiga = notaAntiga;
        this.notaNova = notaNova;
        this.autorAlteracao = autorAlteracao;
    }

    public LocalDate getDataAlteracao() {
        return dataAlteracao;
    }

    public void setDataAlteracao(LocalDate dataAlteracao) {
        this.dataAlteracao = dataAlteracao;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public double getNotaAntiga() {
        return notaAntiga;
    }

    public void setNotaAntiga(double notaAntiga) {
        this.notaAntiga = notaAntiga;
    }

    public double getNotaNova() {
        return notaNova;
    }

    public void setNotaNova(double notaNova) {
        this.notaNova = notaNova;
    }

    public String getAutorAlteracao() {
        return autorAlteracao;
    }

    public void setAutorAlteracao(String autorAlteracao) {
        this.autorAlteracao = autorAlteracao;
    }
}