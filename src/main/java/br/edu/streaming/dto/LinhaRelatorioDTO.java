package br.edu.streaming.dto;

/** Linha genérica de relatório: rótulo (eixo X), série opcional e valor (eixo Y). */
public class LinhaRelatorioDTO {
    private final String rotulo;
    private final String serie;
    private final double valor;

    public LinhaRelatorioDTO(String rotulo, double valor) { this(rotulo, null, valor); }
    public LinhaRelatorioDTO(String rotulo, String serie, double valor) {
        this.rotulo = rotulo; this.serie = serie; this.valor = valor;
    }
    public String getRotulo() { return rotulo; }
    public String getSerie() { return serie; }
    public double getValor() { return valor; }
}
