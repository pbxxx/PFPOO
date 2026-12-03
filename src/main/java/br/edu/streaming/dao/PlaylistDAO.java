package br.edu.streaming.dao;

import br.edu.streaming.dto.PlaylistDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO {
    private final MusicaDAO musicaDAO = new MusicaDAO();

    public int inserir(PlaylistDTO p) throws SQLException {
        String sql = "INSERT INTO playlist (usuario_id, nome, descricao, publica, data_criacao) VALUES (?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getUsuarioId());
            ps.setString(2, p.getNome());
            ps.setString(3, p.getDescricao());
            ps.setBoolean(4, p.isPublica());
            ps.setDate(5, Date.valueOf(p.getDataCriacao()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); p.setId(rs.getInt(1)); return p.getId(); }
        }
    }

    public void atualizar(PlaylistDTO p) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE playlist SET nome=?, descricao=?, publica=? WHERE id=?")) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setBoolean(3, p.isPublica());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("DELETE FROM playlist WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public PlaylistDTO buscarPorId(int id) throws SQLException {
        List<PlaylistDTO> l = consultar("SELECT * FROM playlist WHERE id=?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    public List<PlaylistDTO> listarPorUsuario(int usuarioId) throws SQLException {
        return consultar("SELECT * FROM playlist WHERE usuario_id=? ORDER BY nome", usuarioId);
    }

    // ---------- classe de associação PlaylistMusica ----------
    public void adicionarMusica(int playlistId, int musicaId, int posicao) throws SQLException {
        String sql = "INSERT INTO playlist_musica (playlist_id, musica_id, posicao, data_adicao) VALUES (?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, musicaId);
            ps.setInt(3, posicao);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    public void removerMusica(int playlistId, int musicaId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM playlist_musica WHERE playlist_id=? AND musica_id=?")) {
            ps.setInt(1, playlistId);
            ps.setInt(2, musicaId);
            ps.executeUpdate();
        }
    }

    public boolean contem(int playlistId, int musicaId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM playlist_musica WHERE playlist_id=? AND musica_id=?")) {
            ps.setInt(1, playlistId);
            ps.setInt(2, musicaId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public int proximaPosicao(int playlistId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(posicao),0)+1 FROM playlist_musica WHERE playlist_id=?")) {
            ps.setInt(1, playlistId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private List<PlaylistDTO> consultar(String sql, int param) throws SQLException {
        List<PlaylistDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlaylistDTO p = new PlaylistDTO();
                    p.setId(rs.getInt("id"));
                    p.setUsuarioId(rs.getInt("usuario_id"));
                    p.setNome(rs.getString("nome"));
                    p.setDescricao(rs.getString("descricao"));
                    p.setPublica(rs.getBoolean("publica"));
                    p.setDataCriacao(rs.getDate("data_criacao").toLocalDate());
                    lista.add(p);
                }
            }
        }
        for (PlaylistDTO p : lista) p.setMusicas(musicaDAO.listarPorPlaylist(p.getId()));
        return lista;
    }
}
