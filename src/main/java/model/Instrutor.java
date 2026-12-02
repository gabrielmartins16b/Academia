package model;

import java.util.ArrayList;
import java.util.List;

public class Instrutor {
    private int codigo;
    private String nome;
    private String especializacao;
    private List<Modalidade> modalidades = new ArrayList<>();

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecializacao() { return especializacao; }
    public void setEspecializacao(String especializacao) { this.especializacao = especializacao; }
    public List<Modalidade> getModalidades() { return modalidades; }
    public void setModalidades(List<Modalidade> modalidades) { this.modalidades = modalidades; }
}
