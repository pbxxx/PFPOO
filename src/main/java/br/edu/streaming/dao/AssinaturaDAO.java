package br.edu.streaming.dao;

import br.edu.streaming.dto.AssinaturaDTO;
import br.edu.streaming.dto.StatusAssinatura;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssinaturaDAO {
    private static final String SELECT =
        "SELECT a.*, p.id AS pl_id, p.nome AS pl_nome, p.preco_mensal AS pl_preco_mensal, " +
        "p.qualidade_audio AS pl_qualidade_audio, p.max_dispositivos AS pl_max_dispositivos " +
        "FROM assinatura a JOIN plano p ON p.id = a.plano_id ";

    public int inserir(AssinaturaDTO a) throws SQLException {
        String sql = "INSERT INTO assinatura (usuario_id, plano_id, data_inicio, data_fim, status) VALUES (?,?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getUsuarioId());
            ps.setInt(2, a.getPlano().getId());
            ps.setDate(3, Date.valueOf(a.getDataInicio()));
            if (a.getDataFim() == null) ps.setNull(4, Types.DATE); else ps.setDate(4, Date.valueOf(a.getDataFim()));
            ps.setString(5, a.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); a.setId(rs.getInt(1)); return a.getId(); }
        }
    }

    public void atualizarStatus(int id, StatusAssinatura status, java.time.LocalDate dataFim) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE assinatura SET status=?, data_fim=? WHERE id=?")) {
            ps.setString(1, status.name());
            if (dataFim == null) ps.setNull(2, Types.DATE); else ps.setDate(2, Date.valueOf(dataFim));
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public AssinaturaDTO buscarAtivaPorUsuario(int usuarioId) throws SQLException {
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE a.usuario_id=? AND a.status='ATIVA'")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    public List<AssinaturaDTO> listarPorUsuario(int usuarioId) throws SQLException {
        List<AssinaturaDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE a.usuario_id=? ORDER BY a.data_inicio")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
        }
        return lista;
    }

    private AssinaturaDTO mapear(ResultSet rs) throws SQLException {
        AssinaturaDTO a = new AssinaturaDTO();
        a.setId(rs.getInt("id"));
        a.setUsuarioId(rs.getInt("usuario_id"));
        a.setPlano(PlanoDAO.mapear(rs, "pl_"));
        a.setDataInicio(rs.getDate("data_inicio").toLocalDate());
        Date fim = rs.getDate("data_fim");
        a.setDataFim(fim == null ? null : fim.toLocalDate());
        a.setStatus(StatusAssinatura.valueOf(rs.getString("status")));
        return a;
    }
}
