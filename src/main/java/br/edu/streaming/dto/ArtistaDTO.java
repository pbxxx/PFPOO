package br.edu.streaming.dto;

public class ArtistaDTO {
    private int id;
    private String nome;
    private String pais;
    private int seguidores;
    private String spotifyId;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public int getSeguidores() { return seguidores; }
    public void setSeguidores(int s) { this.seguidores = s; }
    public String getSpotifyId() { return spotifyId; }
    public void setSpotifyId(String s) { this.spotifyId = s; }

    @Override public String toString() { return String.format("[%d] %s (%s)", id, nome, pais == null ? "-" : pais); }
}
