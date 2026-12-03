package br.edu.streaming.dao;

import br.edu.streaming.dto.*;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MusicaDAO {

    public int inserir(MusicaDTO m) throws SQLException {
        String sql = "INSERT INTO musica (album_id, titulo, duracao_ms, numero_faixa, popularidade, explicita, spotify_id) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getAlbumId());
            ps.setString(2, m.getTitulo());
            ps.setInt(3, m.getDuracaoMs());
            ps.setInt(4, m.getNumeroFaixa());
            ps.setInt(5, m.getPopularidade());
            ps.setBoolean(6, m.isExplicita());
            ps.setString(7, m.getSpotifyId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); m.setId(rs.getInt(1)); return m.getId(); }
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("DELETE FROM musica WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Associação N:N Musica-Artista (classe de associação com o atributo "papel"). */
    public void vincularArtista(int musicaId, int artistaId, String papel) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("INSERT IGNORE INTO musica_artista (musica_id, artista_id, papel) VALUES (?,?,?)")) {
            ps.setInt(1, musicaId);
            ps.setInt(2, artistaId);
            ps.setString(3, papel);
            ps.executeUpdate();
        }
    }

    public MusicaDTO buscarPorId(int id) throws SQLException {
        List<MusicaDTO> l = consultar("SELECT * FROM musica WHERE id=?", ps -> ps.setInt(1, id));
        return l.isEmpty() ? null : l.get(0);
    }

    public MusicaDTO buscarPorSpotifyId(String sid) throws SQLException {
        List<MusicaDTO> l = consultar("SELECT * FROM musica WHERE spotify_id=?", ps -> ps.setString(1, sid));
        return l.isEmpty() ? null : l.get(0);
    }

    public List<MusicaDTO> buscarPorTitulo(String trecho) throws SQLException {
        return consultar("SELECT * FROM musica WHERE titulo LIKE ? ORDER BY titulo", ps -> ps.setString(1, "%" + trecho + "%"));
    }

    public List<MusicaDTO> listarPorAlbum(int albumId) throws SQLException {
        return consultar("SELECT * FROM musica WHERE album_id=? ORDER BY numero_faixa", ps -> ps.setInt(1, albumId));
    }

    public List<MusicaDTO> listarPorPlaylist(int playlistId) throws SQLException {
        return consultar("SELECT m.* FROM musica m JOIN playlist_musica pm ON pm.musica_id = m.id WHERE pm.playlist_id=? ORDER BY pm.posicao",
                ps -> ps.setInt(1, playlistId));
    }

    public List<MusicaDTO> listarCurtidasPorUsuario(int usuarioId) throws SQLException {
        return consultar("SELECT m.* FROM musica m JOIN curtida c ON c.musica_id = m.id WHERE c.usuario_id=? ORDER BY c.data_curtida DESC",
                ps -> ps.setInt(1, usuarioId));
    }

    public List<MusicaDTO> listarTodos() throws SQLException {
        return consultar("SELECT * FROM musica ORDER BY titulo", ps -> { });
    }

    // ---------- auxiliares ----------
    private interface Param { void set(PreparedStatement ps) throws SQLException; }

    private List<MusicaDTO> consultar(String sql, Param param) throws SQLException {
        List<MusicaDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            param.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MusicaDTO m = new MusicaDTO();
                    m.setId(rs.getInt("id"));
                    m.setAlbumId(rs.getInt("album_id"));
                    m.setTitulo(rs.getString("titulo"));
                    m.setDuracaoMs(rs.getInt("duracao_ms"));
                    m.setNumeroFaixa(rs.getInt("numero_faixa"));
                    m.setPopularidade(rs.getInt("popularidade"));
                    m.setExplicita(rs.getBoolean("explicita"));
                    m.setSpotifyId(rs.getString("spotify_id"));
                    lista.add(m);
                }
            }
            for (MusicaDTO m : lista) carregarRelacionamentos(c, m);
        }
        return lista;
    }

    private void carregarRelacionamentos(Connection c, MusicaDTO m) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT a.* FROM artista a JOIN musica_artista ma ON ma.artista_id = a.id WHERE ma.musica_id=? ORDER BY ma.papel, a.nome")) {
            ps.setInt(1, m.getId());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) m.getArtistas().add(ArtistaDAO.mapear(rs)); }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT g.id, g.nome FROM genero g JOIN musica_genero mg ON mg.genero_id = g.id WHERE mg.musica_id=?")) {
            ps.setInt(1, m.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { GeneroDTO g = new GeneroDTO(rs.getString("nome")); g.setId(rs.getInt("id")); m.getGeneros().add(g); }
            }
        }
    }
}
