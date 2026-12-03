package br.edu.streaming.dto;

public class PlanoDTO {
    private int id;
    private String nome;
    private double precoMensal;
    private QualidadeAudio qualidadeAudio;
    private int maxDispositivos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getPrecoMensal() { return precoMensal; }
    public void setPrecoMensal(double p) { this.precoMensal = p; }
    public QualidadeAudio getQualidadeAudio() { return qualidadeAudio; }
    public void setQualidadeAudio(QualidadeAudio q) { this.qualidadeAudio = q; }
    public int getMaxDispositivos() { return maxDispositivos; }
    public void setMaxDispositivos(int m) { this.maxDispositivos = m; }

    @Override public String toString() { return String.format("[%d] %s - R$ %.2f (%d disp.)", id, nome, precoMensal, maxDispositivos); }
}
