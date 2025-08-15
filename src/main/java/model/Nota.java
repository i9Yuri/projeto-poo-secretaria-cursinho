package model;

public class Nota {

    private String tipo;
    private String materia;
    private double valor;

    public Nota(String tipo, String materia, double valor) {
        this.tipo = tipo;
        this.materia = materia;
        this.valor = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }
}