package br.edu.streaming.dao;

import br.edu.streaming.dto.LinhaRelatorioDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class RelatorioDAO {

    public List<LinhaRelatorioDTO> topMusicas(int limite) throws SQLException {
        return consultar("SELECT CONCAT(ar.nome, ' - ', m.titulo) AS rotulo, NULL AS serie, COUNT(*) AS valor " +
                "FROM reproducao r JOIN musica m ON m.id = r.musica_id JOIN album al ON al.id = m.album_id " +
                "JOIN artista ar ON ar.id = al.artista_id GROUP BY m.id, ar.nome, m.titulo ORDER BY valor DESC LIMIT ?", limite);
    }


    public List<LinhaRelatorioDTO> topArtistas(int limite) throws SQLException {
        return consultar("SELECT a.nome AS rotulo, NULL AS serie, COUNT(*) AS valor FROM reproducao r " +
                "JOIN musica_artista ma ON ma.musica_id = r.musica_id JOIN artista a ON a.id = ma.artista_id " +
                "GROUP BY a.id, a.nome ORDER BY valor DESC LIMIT ?", limite);
    }

    public List<LinhaRelatorioDTO> reproducoesPorGenero() throws SQLException {
        return consultar("SELECT g.nome AS rotulo, NULL AS serie, COUNT(*) AS valor FROM reproducao r " +
                "JOIN musica_genero mg ON mg.musica_id = r.musica_id JOIN genero g ON g.id = mg.genero_id " +
                "GROUP BY g.id, g.nome ORDER BY valor DESC", -1);
    }

    public List<LinhaRelatorioDTO> reproducoesPorMes() throws SQLException {
        return consultar("SELECT DATE_FORMAT(data_hora, '%Y-%m') AS rotulo, NULL AS serie, COUNT(*) AS valor " +
                "FROM reproducao GROUP BY rotulo ORDER BY rotulo", -1);
    }

    public List<LinhaRelatorioDTO> reproducoesPorHora() throws SQLException {
        return consultar("SELECT LPAD(HOUR(data_hora), 2, '0') AS rotulo, NULL AS serie, COUNT(*) AS valor " +
                "FROM reproducao GROUP BY rotulo ORDER BY rotulo", -1);
    }


    public List<LinhaRelatorioDTO> tempoEscutaPorUsuario(int limite) throws SQLException {
        return consultar("SELECT u.nome AS rotulo, NULL AS serie, ROUND(SUM(r.segundos_ouvidos)/3600, 2) AS valor " +
                "FROM reproducao r JOIN usuario u ON u.id = r.usuario_id GROUP BY u.id, u.nome ORDER BY valor DESC LIMIT ?", limite);
    }


    public List<LinhaRelatorioDTO> receitaMensalPorPlano() throws SQLException {
        LocalDate inicio = primeiraAssinatura();
        if (inicio == null) return new ArrayList<>();
        LocalDate fim = LocalDate.now().withDayOfMonth(1);

        String sql = "WITH RECURSIVE meses AS (" +
                "  SELECT ? AS d UNION ALL SELECT d + INTERVAL 1 MONTH FROM meses WHERE d < ?) " +
                "SELECT DATE_FORMAT(m.d, '%Y-%m') AS rotulo, p.nome AS serie, SUM(p.preco_mensal) AS valor " +
                "FROM meses m JOIN assinatura a ON a.data_inicio <= LAST_DAY(m.d) AND (a.data_fim IS NULL OR a.data_fim >= m.d) " +
                "JOIN plano p ON p.id = a.plano_id GROUP BY rotulo, p.nome ORDER BY rotulo, p.nome";
        List<LinhaRelatorioDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fim));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new LinhaRelatorioDTO(rs.getString("rotulo"), rs.getString("serie"), rs.getDouble("valor")));
            }
        }
        return lista;
    }

    private LocalDate primeiraAssinatura() throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT MIN(data_inicio) FROM assinatura");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            Date min = rs.getDate(1);
            return min == null ? null : min.toLocalDate().withDayOfMonth(1);
        }
    }

    public List<LinhaRelatorioDTO> playlistsMaisOuvidas(int limite) throws SQLException {
        return consultar("SELECT p.nome AS rotulo, NULL AS serie, COUNT(r.id) AS valor FROM playlist p " +
                "JOIN playlist_musica pm ON pm.playlist_id = p.id JOIN reproducao r ON r.musica_id = pm.musica_id " +
                "GROUP BY p.id, p.nome ORDER BY valor DESC LIMIT ?", limite);
    }

    public List<LinhaRelatorioDTO> usuariosPorTipo() throws SQLException {
        return consultar("SELECT tipo AS rotulo, NULL AS serie, COUNT(*) AS valor FROM usuario GROUP BY tipo", -1);
    }

    public List<LinhaRelatorioDTO> reproducoesPorDispositivo() throws SQLException {
        return consultar("SELECT dispositivo AS rotulo, NULL AS serie, COUNT(*) AS valor FROM reproducao GROUP BY dispositivo ORDER BY valor DESC", -1);
    }

    private List<LinhaRelatorioDTO> consultar(String sql, int limite) throws SQLException {
        List<LinhaRelatorioDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (limite >= 0) ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new LinhaRelatorioDTO(rs.getString("rotulo"), rs.getString("serie"), rs.getDouble("valor")));
            }
        }
        return lista;
    }
}
