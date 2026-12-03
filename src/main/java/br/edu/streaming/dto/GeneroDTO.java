package br.edu.streaming.dto;

public class GeneroDTO {
    private int id;
    private String nome;

    public GeneroDTO() { }
    public GeneroDTO(String nome) { this.nome = nome; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    @Override public String toString() { return nome; }
}
