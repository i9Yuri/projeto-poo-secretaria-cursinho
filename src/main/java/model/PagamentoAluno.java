package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PagamentoAluno {

    private int id;
    private Aluno aluno;
    private BigDecimal valorPago;
    private LocalDate dataPagamento;

    public PagamentoAluno() {
    }

    public PagamentoAluno(Aluno aluno, BigDecimal valorPago, LocalDate dataPagamento) {
        this.aluno = aluno;
        this.valorPago = valorPago;
        this.dataPagamento = dataPagamento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = valorPago;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
}