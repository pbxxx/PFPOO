package br.edu.streaming.dto;

import java.time.LocalDate;

public class AssinaturaDTO {
    private int id;
    private int usuarioId;
    private PlanoDTO plano;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private StatusAssinatura status;

    public boolean estaAtiva() { return status == StatusAssinatura.ATIVA; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int u) { this.usuarioId = u; }
    public PlanoDTO getPlano() { return plano; }
    public void setPlano(PlanoDTO p) { this.plano = p; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate d) { this.dataInicio = d; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate d) { this.dataFim = d; }
    public StatusAssinatura getStatus() { return status; }
    public void setStatus(StatusAssinatura s) { this.status = s; }

    @Override public String toString() {
        return String.format("Assinatura %d: %s | %s -> %s | %s", id, plano != null ? plano.getNome() : "?", dataInicio,
                dataFim == null ? "atual" : dataFim, status);
    }
}
