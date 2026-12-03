package br.edu.streaming.dao;

import br.edu.streaming.dto.ReproducaoDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReproducaoDAO {

    public long inserir(ReproducaoDTO r) throws SQLException {
        String sql = "INSERT INTO reproducao (usuario_id, musica_id, data_hora, segundos_ouvidos, dispositivo) VALUES (?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getMusicaId());
            ps.setTimestamp(3, Timestamp.valueOf(r.getDataHora()));
            ps.setInt(4, r.getSegundosOuvidos());
            ps.setString(5, r.getDispositivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); r.setId(rs.getLong(1)); return r.getId(); }
        }
    }

    /** Últimas reproduções de um usuário (mais recentes primeiro). */
    public List<ReproducaoDTO> listarPorUsuario(int usuarioId, int limite) throws SQLException {
        List<ReproducaoDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM reproducao WHERE usuario_id=? ORDER BY data_hora DESC LIMIT ?";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReproducaoDTO r = new ReproducaoDTO();
                    r.setId(rs.getLong("id"));
                    r.setUsuarioId(rs.getInt("usuario_id"));
                    r.setMusicaId(rs.getInt("musica_id"));
                    r.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                    r.setSegundosOuvidos(rs.getInt("segundos_ouvidos"));
                    r.setDispositivo(rs.getString("dispositivo"));
                    lista.add(r);
                }
            }
        }
        return lista;
    }

    public long contarTotal() throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM reproducao")) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
