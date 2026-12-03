package br.edu.streaming.app;

import br.edu.streaming.bo.RelatorioBO;
import br.edu.streaming.dto.LinhaRelatorioDTO;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.*;

/** Gera relatorio.html com gráficos (Chart.js via CDN) a partir dos dados do banco. */
public class GeradorRelatorioHTML {
    private final RelatorioBO bo = new RelatorioBO();
    private final StringBuilder cards = new StringBuilder();
    private final StringBuilder scripts = new StringBuilder();
    private int n = 0;

    public void gerar(Path destino) throws SQLException, IOException {
        List<LinhaRelatorioDTO> porMes = bo.porMes();
        List<LinhaRelatorioDTO> receita = bo.receitaPorPlano();
        double totalPlays = porMes.stream().mapToDouble(LinhaRelatorioDTO::getValor).sum();
        double horas = bo.tempoPorUsuario().stream().mapToDouble(LinhaRelatorioDTO::getValor).sum();
        String ultimoMes = receita.isEmpty() ? "" : receita.get(receita.size() - 1).getRotulo();
        double receitaUltimo = receita.stream().filter(l -> l.getRotulo().equals(ultimoMes)).mapToDouble(LinhaRelatorioDTO::getValor).sum();

        grafico("Top 10 músicas mais ouvidas", "bar", "y", simples(bo.topMusicas(), "Reproduções"), false);
        grafico("Top 10 artistas (principal + participações)", "bar", "y", simples(bo.topArtistas(), "Reproduções"), false);
        grafico("Reproduções por gênero", "doughnut", null, simples(bo.porGenero(), "Reproduções"), false);
        grafico("Reproduções por mês", "line", null, simples(porMes, "Reproduções"), false);
        grafico("Reproduções por hora do dia", "bar", null, simples(bo.porHora(), "Reproduções"), false);
        grafico("Receita mensal por plano (R$)", "bar", null, porSerie(receita), true);
        grafico("Top 10 usuários por horas de escuta", "bar", "y", simples(bo.tempoPorUsuario(), "Horas"), false);
        grafico("Playlists mais ouvidas", "bar", "y", simples(bo.playlistsMaisOuvidas(), "Reproduções"), false);
        grafico("Usuários Free x Premium", "pie", null, simples(bo.usuariosPorTipo(), "Usuários"), false);
        grafico("Reproduções por dispositivo", "pie", null, simples(bo.porDispositivo(), "Reproduções"), false);

        String html = "<!DOCTYPE html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\"><title>Relatórios - Streaming Musical</title>"
            + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
            + "<script src=\"https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js\"></script>"
            + "<style>body{font-family:system-ui,Segoe UI,sans-serif;background:#121212;color:#fff;margin:0;padding:24px}"
            + "h1{margin:0 0 4px}h1 span{color:#1db954}.sub{color:#b3b3b3;margin-bottom:20px}"
            + ".kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:12px;margin-bottom:20px}"
            + ".kpi{background:#1e1e1e;border-radius:10px;padding:16px}.kpi b{display:block;font-size:28px;color:#1db954}"
            + ".grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(420px,1fr));gap:16px}"
            + ".card{background:#1e1e1e;border-radius:10px;padding:16px}.card h3{margin:0 0 10px;font-size:16px}"
            + ".box{position:relative;height:320px}</style></head><body>"
            + "<h1>Streaming <span>Musical</span> - Relatórios</h1><div class=\"sub\">Gerado a partir do banco de dados MySQL</div>"
            + "<div class=\"kpis\">"
            + kpi("Reproduções registradas", String.format("%,.0f", totalPlays))
            + kpi("Horas (top 10 usuários)", String.format("%,.1f h", horas))
            + kpi("Receita em " + ultimoMes, String.format("R$ %,.2f", receitaUltimo))
            + "</div><div class=\"grid\">" + cards + "</div>"
            + "<script>Chart.defaults.color='#d0d0d0';const C=['#1db954','#1e90ff','#ff9f1a','#e91e63','#9c27b0','#00bcd4','#ffd54f','#8bc34a','#ff7043','#607d8b','#795548','#cddc39'];"
            + scripts + "</script></body></html>";
        Files.writeString(destino, html, StandardCharsets.UTF_8);
    }

    private String kpi(String rotulo, String valor) { return "<div class=\"kpi\">" + rotulo + "<b>" + valor + "</b></div>"; }

    // ---------- construção dos gráficos ----------
    private record Dados(List<String> rotulos, Map<String, List<Double>> series) { }

    private Dados simples(List<LinhaRelatorioDTO> linhas, String nomeSerie) {
        List<String> r = new ArrayList<>(); List<Double> v = new ArrayList<>();
        for (LinhaRelatorioDTO l : linhas) { r.add(l.getRotulo()); v.add(l.getValor()); }
        Map<String, List<Double>> s = new LinkedHashMap<>(); s.put(nomeSerie, v);
        return new Dados(r, s);
    }

    private Dados porSerie(List<LinhaRelatorioDTO> linhas) {
        TreeSet<String> meses = new TreeSet<>(); LinkedHashSet<String> series = new LinkedHashSet<>();
        for (LinhaRelatorioDTO l : linhas) { meses.add(l.getRotulo()); series.add(l.getSerie()); }
        Map<String, List<Double>> s = new LinkedHashMap<>();
        for (String serie : series) {
            List<Double> v = new ArrayList<>();
            for (String m : meses) v.add(linhas.stream().filter(l -> l.getRotulo().equals(m) && serie.equals(l.getSerie())).mapToDouble(LinhaRelatorioDTO::getValor).sum());
            s.put(serie, v);
        }
        return new Dados(new ArrayList<>(meses), s);
    }

    private void grafico(String titulo, String tipo, String eixoIndice, Dados d, boolean empilhado) {
        String id = "g" + (n++);
        cards.append("<div class=\"card\"><h3>").append(esc(titulo)).append("</h3><div class=\"box\"><canvas id=\"").append(id).append("\"></canvas></div></div>");
        boolean circular = tipo.equals("pie") || tipo.equals("doughnut");
        StringBuilder ds = new StringBuilder();
        int i = 0;
        for (Map.Entry<String, List<Double>> e : d.series().entrySet()) {
            ds.append(i++ > 0 ? "," : "").append("{label:\"").append(esc(e.getKey())).append("\",data:").append(e.getValue());
            if (circular) ds.append(",backgroundColor:C");
            else if (tipo.equals("line")) ds.append(",borderColor:C[0],backgroundColor:C[0],tension:.3");
            else if (empilhado) ds.append(",backgroundColor:C[").append((i - 1) % 12).append("]");
            else ds.append(",backgroundColor:C[0]");
            ds.append("}");
        }
        StringBuilder rot = new StringBuilder("[");
        for (int k = 0; k < d.rotulos().size(); k++) rot.append(k > 0 ? "," : "").append("\"").append(esc(d.rotulos().get(k))).append("\"");
        rot.append("]");
        String opcoes = "{responsive:true,maintainAspectRatio:false"
            + (eixoIndice != null ? ",indexAxis:'" + eixoIndice + "'" : "")
            + ",plugins:{legend:{display:" + (circular || d.series().size() > 1) + "}}"
            + (empilhado ? ",scales:{x:{stacked:true},y:{stacked:true}}" : "") + "}";
        scripts.append("new Chart(document.getElementById('").append(id).append("'),{type:'").append(tipo)
               .append("',data:{labels:").append(rot).append(",datasets:[").append(ds).append("]},options:").append(opcoes).append("});\n");
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c").replace("\n", " ");
    }
}
