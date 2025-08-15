package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Aluno extends Pessoa {

    private String login;
    private LocalDate dataNascimento;
    private String endereco;
    private String curso;
    private String caminhoFoto;
    private BigDecimal saldoDevedor;
    private Map<String, Double> performanceCadernos;

    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private List<HistoricoAlteracao> historico = new ArrayList<>();


    public Aluno(String login, String nome, LocalDate dataNascimento, String endereco, String curso) {
        super(nome);
        this.login = login;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.curso = curso;
        this.caminhoFoto = "";
        this.saldoDevedor = BigDecimal.ZERO;
        this.performanceCadernos = new HashMap<>();
        this.avaliacoes = new ArrayList<>();
        this.historico = new ArrayList<>();
    }


    public List<Avaliacao> getAvaliacoes() {
        if (this.avaliacoes == null) {
            this.avaliacoes = new ArrayList<>();
        }
        return avaliacoes;
    }

    public void setAvaliacoes(List<Avaliacao> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }

    public List<HistoricoAlteracao> getHistorico() {
        if (this.historico == null) {
            this.historico = new ArrayList<>();
        }
        return historico;
    }

    public void setHistorico(List<HistoricoAlteracao> historico) {
        this.historico = historico;
    }



    public String getLogin() {
        return login;
    }

    public Map<String, Double> getPerformanceCadernos() {
        return performanceCadernos;
    }

    public void setPerformanceCadernos(Map<String, Double> performanceCadernos) {
        this.performanceCadernos = performanceCadernos;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public BigDecimal getSaldoDevedor() {
        return saldoDevedor;
    }

    public void setSaldoDevedor(BigDecimal saldoDevedor) {
        this.saldoDevedor = saldoDevedor;
    }



    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }

    @Override
    public String getDetalhes() {
        return "Aluno: " + getNome() + " (Curso: " + getCurso() + ")";
    }
}