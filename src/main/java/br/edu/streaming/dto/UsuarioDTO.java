package br.edu.streaming.dto;

import java.time.LocalDate;

public abstract class UsuarioDTO {
    private int id;
    private String nome;
    private String email;
    private LocalDate dataCadastro;

    public abstract boolean podeOuvirOffline();
    public abstract QualidadeAudio getQualidadeMaxima();
    public abstract String getTipo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate d) { this.dataCadastro = d; }

    @Override public String toString() { return String.format("[%d] %s <%s> (%s)", id, nome, email, getTipo()); }
}
