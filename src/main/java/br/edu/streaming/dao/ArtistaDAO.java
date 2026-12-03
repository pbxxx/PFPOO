package br.edu.streaming.dao;

import br.edu.streaming.dto.ArtistaDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArtistaDAO {

    public int inserir(ArtistaDTO a) throws SQLException {
        String sql = "INSERT INTO artista (nome, pais, seguidores, spotify_id) VALUES (?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNome());
            ps.setString(2, a.getPais());
            ps.setInt(3, a.getSeguidores());
            ps.setString(4, a.getSpotifyId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); a.setId(rs.getInt(1)); return a.getId(); }
        }
    }

    public void atualizar(ArtistaDTO a) throws SQLException {
        String sql = "UPDATE artista SET nome=?, pais=?, seguidores=?, spotify_id=? WHERE id=?";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNome());
            ps.setString(2, a.getPais());
            ps.setInt(3, a.getSeguidores());
            ps.setString(4, a.getSpotifyId());
            ps.setInt(5, a.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("DELETE FROM artista WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ArtistaDTO buscarPorId(int id) throws SQLException {
        return um("SELECT * FROM artista WHERE id=?", ps -> ps.setInt(1, id));
    }

    public ArtistaDTO buscarPorSpotifyId(String sid) throws SQLException {
        return um("SELECT * FROM artista WHERE spotify_id=?", ps -> ps.setString(1, sid));
    }

    public ArtistaDTO buscarPorNomeExato(String nome) throws SQLException {
        return um("SELECT * FROM artista WHERE nome=?", ps -> ps.setString(1, nome));
    }

    public List<ArtistaDTO> buscarPorNome(String trecho) throws SQLException {
        List<ArtistaDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("SELECT * FROM artista WHERE nome LIKE ? ORDER BY nome")) {
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
        }
        return lista;
    }

    public List<ArtistaDTO> listarTodos() throws SQLException {
        List<ArtistaDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM artista ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private ArtistaDTO um(String sql, PreparedStatementBinder binder) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    static ArtistaDTO mapear(ResultSet rs) throws SQLException {
        ArtistaDTO a = new ArtistaDTO();
        a.setId(rs.getInt("id"));
        a.setNome(rs.getString("nome"));
        a.setPais(rs.getString("pais"));
        a.setSeguidores(rs.getInt("seguidores"));
        a.setSpotifyId(rs.getString("spotify_id"));
        return a;
    }
}
