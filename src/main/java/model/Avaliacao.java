package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Avaliacao {

    private String nome;
    private LocalDate data;
    private List<Nota> notasDaAvaliacao;

    public Avaliacao(String nome, LocalDate data) {
        this.nome = nome;
        this.data = data;
        this.notasDaAvaliacao = new ArrayList<>();
    }

    // Getters e Setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public List<Nota> getNotasDaAvaliacao() {
        if (this.notasDaAvaliacao == null) {
            this.notasDaAvaliacao = new ArrayList<>();
        }
        return notasDaAvaliacao;
    }

    public void setNotasDaAvaliacao(List<Nota> notasDaAvaliacao) {
        this.notasDaAvaliacao = notasDaAvaliacao;
    }
}