package br.edu.streaming.bo;

import br.edu.streaming.dao.RelatorioDAO;
import br.edu.streaming.dto.LinhaRelatorioDTO;

import java.sql.SQLException;
import java.util.List;

/** Camada de negócio dos relatórios (delega ao RelatorioDAO e formata para o console). */
public class RelatorioBO {
    private final RelatorioDAO dao = new RelatorioDAO();

    public List<LinhaRelatorioDTO> topMusicas() throws SQLException { return dao.topMusicas(10); }
    public List<LinhaRelatorioDTO> topArtistas() throws SQLException { return dao.topArtistas(10); }
    public List<LinhaRelatorioDTO> porGenero() throws SQLException { return dao.reproducoesPorGenero(); }
    public List<LinhaRelatorioDTO> porMes() throws SQLException { return dao.reproducoesPorMes(); }
    public List<LinhaRelatorioDTO> porHora() throws SQLException { return dao.reproducoesPorHora(); }
    public List<LinhaRelatorioDTO> tempoPorUsuario() throws SQLException { return dao.tempoEscutaPorUsuario(10); }
    public List<LinhaRelatorioDTO> receitaPorPlano() throws SQLException { return dao.receitaMensalPorPlano(); }
    public List<LinhaRelatorioDTO> playlistsMaisOuvidas() throws SQLException { return dao.playlistsMaisOuvidas(10); }
    public List<LinhaRelatorioDTO> usuariosPorTipo() throws SQLException { return dao.usuariosPorTipo(); }
    public List<LinhaRelatorioDTO> porDispositivo() throws SQLException { return dao.reproducoesPorDispositivo(); }

    /** Tabela de texto simples com barras ASCII proporcionais ao valor. */
    public String formatar(String titulo, List<LinhaRelatorioDTO> linhas, String unidade) {
        StringBuilder sb = new StringBuilder("\n=== ").append(titulo).append(" ===\n");
        double max = linhas.stream().mapToDouble(LinhaRelatorioDTO::getValor).max().orElse(1);
        for (LinhaRelatorioDTO l : linhas) {
            int barra = (int) Math.round(l.getValor() / max * 30);
            String rot = l.getSerie() == null ? l.getRotulo() : l.getRotulo() + " / " + l.getSerie();
            sb.append(String.format("%-42s %10.2f %s %s%n", rot.length() > 42 ? rot.substring(0, 41) + "…" : rot, l.getValor(), unidade, "█".repeat(barra)));
        }
        return sb.toString();
    }
}
