package br.edu.streaming.dao;

import br.edu.streaming.dto.*;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acesso a dados de Usuario. Herança mapeada em tabela única (coluna "tipo"). */
public class UsuarioDAO {

    public int inserir(UsuarioDTO u) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, data_cadastro, tipo, limite_pulos_hora, offline_habilitado) VALUES (?,?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, u);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                u.setId(rs.getInt(1));
                return u.getId();
            }
        }
    }

    public void atualizar(UsuarioDTO u) throws SQLException {
        String sql = "UPDATE usuario SET nome=?, email=?, data_cadastro=?, tipo=?, limite_pulos_hora=?, offline_habilitado=? WHERE id=?";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, u);
            ps.setInt(7, u.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("DELETE FROM usuario WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public UsuarioDTO buscarPorId(int id) throws SQLException {
        return buscarUm("SELECT * FROM usuario WHERE id=?", String.valueOf(id));
    }

    public UsuarioDTO buscarPorEmail(String email) throws SQLException {
        return buscarUm("SELECT * FROM usuario WHERE email=?", email);
    }

    public List<UsuarioDTO> listarTodos() throws SQLException {
        List<UsuarioDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM usuario ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ---------- auxiliares ----------
    private UsuarioDTO buscarUm(String sql, String param) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (sql.contains("id=?")) ps.setInt(1, Integer.parseInt(param)); else ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private void preencher(PreparedStatement ps, UsuarioDTO u) throws SQLException {
        ps.setString(1, u.getNome());
        ps.setString(2, u.getEmail());
        ps.setDate(3, Date.valueOf(u.getDataCadastro()));
        ps.setString(4, u.getTipo());
        if (u instanceof UsuarioFreeDTO f) {
            ps.setInt(5, f.getLimitePulosPorHora());
            ps.setNull(6, Types.BOOLEAN);
        } else {
            ps.setNull(5, Types.INTEGER);
            ps.setBoolean(6, ((UsuarioPremiumDTO) u).isOfflineHabilitado());
        }
    }

    /** Decide qual subclasse instanciar a partir da coluna "tipo". */
    private UsuarioDTO mapear(ResultSet rs) throws SQLException {
        UsuarioDTO u;
        if ("PREMIUM".equals(rs.getString("tipo"))) {
            UsuarioPremiumDTO p = new UsuarioPremiumDTO();
            p.setOfflineHabilitado(rs.getBoolean("offline_habilitado"));
            u = p;
        } else {
            UsuarioFreeDTO f = new UsuarioFreeDTO();
            f.setLimitePulosPorHora(rs.getInt("limite_pulos_hora"));
            u = f;
        }
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setDataCadastro(rs.getDate("data_cadastro").toLocalDate());
        return u;
    }
}
