package br.edu.streaming.dto;

import java.time.LocalDateTime;

public class ReproducaoDTO {
    private long id;
    private int usuarioId;
    private int musicaId;
    private LocalDateTime dataHora;
    private int segundosOuvidos;
    private String dispositivo;

    /** Conta como reprodução completa a partir de 30 s (regra usada pelo Spotify). */
    public boolean foiCompleta() { return segundosOuvidos >= 30; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int u) { this.usuarioId = u; }
    public int getMusicaId() { return musicaId; }
    public void setMusicaId(int m) { this.musicaId = m; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime d) { this.dataHora = d; }
    public int getSegundosOuvidos() { return segundosOuvidos; }
    public void setSegundosOuvidos(int s) { this.segundosOuvidos = s; }
    public String getDispositivo() { return dispositivo; }
    public void setDispositivo(String d) { this.dispositivo = d; }
}
