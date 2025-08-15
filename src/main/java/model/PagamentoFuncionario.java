package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PagamentoFuncionario {

    private int id;
    private Professor funcionario;
    private BigDecimal salarioBase;
    private BigDecimal bonus;
    private BigDecimal descontos;
    private LocalDate dataPagamento;

    public PagamentoFuncionario() {
    }

    public PagamentoFuncionario(Professor funcionario, BigDecimal salarioBase, BigDecimal bonus, BigDecimal descontos, LocalDate dataPagamento) {
        this.funcionario = funcionario;
        this.salarioBase = salarioBase;
        this.bonus = bonus;
        this.descontos = descontos;
        this.dataPagamento = dataPagamento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Professor getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Professor funcionario) {
        this.funcionario = funcionario;
    }

    public BigDecimal getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(BigDecimal salarioBase) {
        this.salarioBase = salarioBase;
    }

    public BigDecimal getBonus() {
        return bonus;
    }

    public void setBonus(BigDecimal bonus) {
        this.bonus = bonus;
    }

    public BigDecimal getDescontos() {
        return descontos;
    }

    public void setDescontos(BigDecimal descontos) {
        this.descontos = descontos;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public BigDecimal getPagamentoTotal() {
        return this.salarioBase.add(this.bonus).subtract(this.descontos);
    }
}