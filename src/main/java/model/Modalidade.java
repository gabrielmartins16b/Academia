package model;

public class Modalidade {
    private int codigo;
    private String nome;
    private double valorMensal;

    public Modalidade() {}

    public Modalidade(int codigo, String nome, double valorMensal) {
        this.codigo = codigo;
        this.nome = nome;
        this.valorMensal = valorMensal;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getValorMensal() { return valorMensal; }
    public void setValorMensal(double valorMensal) { this.valorMensal = valorMensal; }

    @Override
    public String toString() { return nome; }
}
