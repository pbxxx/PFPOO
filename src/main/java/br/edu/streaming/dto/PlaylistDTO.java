package br.edu.streaming.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDTO {
    private int id;
    private int usuarioId;
    private String nome;
    private String descricao;
    private boolean publica;
    private LocalDate dataCriacao;
    private List<MusicaDTO> musicas = new ArrayList<>(); // ordenadas por posição

    public long getDuracaoTotalMs() { return musicas.stream().mapToLong(MusicaDTO::getDuracaoMs).sum(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int u) { this.usuarioId = u; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String d) { this.descricao = d; }
    public boolean isPublica() { return publica; }
    public void setPublica(boolean p) { this.publica = p; }
    public LocalDate getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDate d) { this.dataCriacao = d; }
    public List<MusicaDTO> getMusicas() { return musicas; }
    public void setMusicas(List<MusicaDTO> m) { this.musicas = m; }

    @Override public String toString() {
        return String.format("[%d] %s (%s) - %d faixas", id, nome, publica ? "pública" : "privada", musicas.size());
    }
}
