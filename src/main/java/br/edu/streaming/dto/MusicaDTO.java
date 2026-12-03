package br.edu.streaming.dto;

import java.util.ArrayList;
import java.util.List;

public class MusicaDTO {
    private int id;
    private int albumId;
    private String titulo;
    private int duracaoMs;
    private int numeroFaixa;
    private int popularidade;
    private boolean explicita;
    private String spotifyId;
    private List<ArtistaDTO> artistas = new ArrayList<>();     // principal + participações
    private List<GeneroDTO> generos = new ArrayList<>();

    public String getDuracaoFormatada() {
        int s = duracaoMs / 1000;
        return String.format("%d:%02d", s / 60, s % 60);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAlbumId() { return albumId; }
    public void setAlbumId(int a) { this.albumId = a; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String t) { this.titulo = t; }
    public int getDuracaoMs() { return duracaoMs; }
    public void setDuracaoMs(int d) { this.duracaoMs = d; }
    public int getNumeroFaixa() { return numeroFaixa; }
    public void setNumeroFaixa(int n) { this.numeroFaixa = n; }
    public int getPopularidade() { return popularidade; }
    public void setPopularidade(int p) { this.popularidade = p; }
    public boolean isExplicita() { return explicita; }
    public void setExplicita(boolean e) { this.explicita = e; }
    public String getSpotifyId() { return spotifyId; }
    public void setSpotifyId(String s) { this.spotifyId = s; }
    public List<ArtistaDTO> getArtistas() { return artistas; }
    public void setArtistas(List<ArtistaDTO> a) { this.artistas = a; }
    public List<GeneroDTO> getGeneros() { return generos; }
    public void setGeneros(List<GeneroDTO> g) { this.generos = g; }

    @Override public String toString() {
        StringBuilder nomes = new StringBuilder();
        for (ArtistaDTO a : artistas) nomes.append(nomes.length() == 0 ? "" : ", ").append(a.getNome());
        return String.format("[%d] %s - %s (%s)", id, nomes, titulo, getDuracaoFormatada());
    }
}
