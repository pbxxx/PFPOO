package br.edu.streaming.dao;

import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.time.LocalDateTime;

public class CurtidaDAO {

    public void inserir(int usuarioId, int musicaId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("INSERT INTO curtida (usuario_id, musica_id, data_curtida) VALUES (?,?,?)")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, musicaId);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    public void excluir(int usuarioId, int musicaId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM curtida WHERE usuario_id=? AND musica_id=?")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, musicaId);
            ps.executeUpdate();
        }
    }

    public boolean existe(int usuarioId, int musicaId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM curtida WHERE usuario_id=? AND musica_id=?")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, musicaId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
