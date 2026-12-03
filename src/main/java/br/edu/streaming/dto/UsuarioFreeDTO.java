package br.edu.streaming.dto;

public class UsuarioFreeDTO extends UsuarioDTO {
    private int limitePulosPorHora = 6;

    @Override public boolean podeOuvirOffline() { return false; }
    @Override public QualidadeAudio getQualidadeMaxima() { return QualidadeAudio.NORMAL; }
    @Override public String getTipo() { return "FREE"; }

    public int getLimitePulosPorHora() { return limitePulosPorHora; }
    public void setLimitePulosPorHora(int v) { this.limitePulosPorHora = v; }
}
