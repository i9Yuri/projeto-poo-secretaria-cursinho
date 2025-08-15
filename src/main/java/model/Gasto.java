package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Gasto {

    private int id;
    private String descricao;
    private String categoria;
    private BigDecimal valor;
    private LocalDate data;

    public Gasto() {
    }

    public Gasto(String descricao, String categoria, BigDecimal valor, LocalDate data) {
        this.descricao = descricao;
        this.categoria = categoria;
        this.valor = valor;
        this.data = data;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }
}