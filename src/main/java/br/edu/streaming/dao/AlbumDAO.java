package br.edu.streaming.dao;

import br.edu.streaming.dto.AlbumDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlbumDAO {
    private final ArtistaDAO artistaDAO = new ArtistaDAO();
    private final MusicaDAO musicaDAO = new MusicaDAO();

    public int inserir(AlbumDTO a) throws SQLException {
        String sql = "INSERT INTO album (artista_id, titulo, data_lancamento, capa_url, spotify_id) VALUES (?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getArtista().getId());
            ps.setString(2, a.getTitulo());
            if (a.getDataLancamento() == null) ps.setNull(3, Types.DATE); else ps.setDate(3, Date.valueOf(a.getDataLancamento()));
            ps.setString(4, a.getCapaUrl());
            ps.setString(5, a.getSpotifyId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); a.setId(rs.getInt(1)); return a.getId(); }
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("DELETE FROM album WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate(); // ON DELETE CASCADE remove as músicas (composição)
        }
    }

    /** Busca o álbum já com suas músicas (composição). */
    public AlbumDTO buscarPorId(int id) throws SQLException {
        AlbumDTO a = um("SELECT * FROM album WHERE id=?", id, null);
        if (a != null) a.setMusicas(musicaDAO.listarPorAlbum(a.getId()));
        return a;
    }

    public AlbumDTO buscarPorSpotifyId(String sid) throws SQLException { return um("SELECT * FROM album WHERE spotify_id=?", 0, sid); }

    public List<AlbumDTO> listarPorArtista(int artistaId) throws SQLException {
        return lista("SELECT * FROM album WHERE artista_id=? ORDER BY data_lancamento", artistaId);
    }

    public List<AlbumDTO> listarTodos() throws SQLException { return lista("SELECT * FROM album ORDER BY titulo", -1); }

    private AlbumDTO um(String sql, int id, String texto) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (texto == null) ps.setInt(1, id); else ps.setString(1, texto);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    private List<AlbumDTO> lista(String sql, int param) throws SQLException {
        List<AlbumDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param >= 0) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
        }
        return lista;
    }

    private AlbumDTO mapear(ResultSet rs) throws SQLException {
        AlbumDTO a = new AlbumDTO();
        a.setId(rs.getInt("id"));
        a.setTitulo(rs.getString("titulo"));
        Date d = rs.getDate("data_lancamento");
        a.setDataLancamento(d == null ? null : d.toLocalDate());
        a.setCapaUrl(rs.getString("capa_url"));
        a.setSpotifyId(rs.getString("spotify_id"));
        a.setArtista(artistaDAO.buscarPorId(rs.getInt("artista_id")));
        return a;
    }
}
