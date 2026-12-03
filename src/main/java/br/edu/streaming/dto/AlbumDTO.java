package br.edu.streaming.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AlbumDTO {
    private int id;
    private ArtistaDTO artista;
    private String titulo;
    private LocalDate dataLancamento;
    private String capaUrl;
    private String spotifyId;
    private List<MusicaDTO> musicas = new ArrayList<>(); // composição

    public long getDuracaoTotalMs() { return musicas.stream().mapToLong(MusicaDTO::getDuracaoMs).sum(); }
    public int getQtdFaixas() { return musicas.size(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public ArtistaDTO getArtista() { return artista; }
    public void setArtista(ArtistaDTO a) { this.artista = a; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String t) { this.titulo = t; }
    public LocalDate getDataLancamento() { return dataLancamento; }
    public void setDataLancamento(LocalDate d) { this.dataLancamento = d; }
    public String getCapaUrl() { return capaUrl; }
    public void setCapaUrl(String c) { this.capaUrl = c; }
    public String getSpotifyId() { return spotifyId; }
    public void setSpotifyId(String s) { this.spotifyId = s; }
    public List<MusicaDTO> getMusicas() { return musicas; }
    public void setMusicas(List<MusicaDTO> m) { this.musicas = m; }

    @Override public String toString() {
        return String.format("[%d] %s - %s (%s)", id, artista != null ? artista.getNome() : "?", titulo, dataLancamento);
    }
}
