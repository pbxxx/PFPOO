package br.edu.streaming.dto;

import java.time.LocalDateTime;

public class CurtidaDTO {
    private int usuarioId;
    private int musicaId;
    private LocalDateTime dataCurtida;

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int u) { this.usuarioId = u; }
    public int getMusicaId() { return musicaId; }
    public void setMusicaId(int m) { this.musicaId = m; }
    public LocalDateTime getDataCurtida() { return dataCurtida; }
    public void setDataCurtida(LocalDateTime d) { this.dataCurtida = d; }
}
