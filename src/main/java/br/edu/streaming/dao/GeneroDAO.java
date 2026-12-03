package br.edu.streaming.dao;

import br.edu.streaming.dto.GeneroDTO;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GeneroDAO {

    /** Retorna o gênero existente com esse nome ou cria um novo. */
    public GeneroDTO buscarOuCriar(String nome) throws SQLException {
        try (Connection c = ConexaoDB.getConexao()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT id, nome FROM genero WHERE nome=?")) {
                ps.setString(1, nome);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) { GeneroDTO g = new GeneroDTO(rs.getString("nome")); g.setId(rs.getInt("id")); return g; }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO genero (nome) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nome);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); GeneroDTO g = new GeneroDTO(nome); g.setId(rs.getInt(1)); return g; }
            }
        }
    }

    public List<GeneroDTO> listarTodos() throws SQLException {
        List<GeneroDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nome FROM genero ORDER BY nome")) {
            while (rs.next()) { GeneroDTO g = new GeneroDTO(rs.getString("nome")); g.setId(rs.getInt("id")); lista.add(g); }
        }
        return lista;
    }

    public void vincularArtista(int artistaId, int generoId) throws SQLException { vincular("artista_genero", "artista_id", artistaId, generoId); }
    public void vincularMusica(int musicaId, int generoId) throws SQLException { vincular("musica_genero", "musica_id", musicaId, generoId); }

    private void vincular(String tabela, String colunaA, int idA, int generoId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("INSERT IGNORE INTO " + tabela + " (" + colunaA + ", genero_id) VALUES (?,?)")) {
            ps.setInt(1, idA);
            ps.setInt(2, generoId);
            ps.executeUpdate();
        }
    }
}
