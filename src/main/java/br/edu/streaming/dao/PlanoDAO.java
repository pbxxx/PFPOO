package br.edu.streaming.dao;

import br.edu.streaming.dto.PlanoDTO;
import br.edu.streaming.dto.QualidadeAudio;
import br.edu.streaming.util.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanoDAO {

    public int inserir(PlanoDTO p) throws SQLException {
        String sql = "INSERT INTO plano (nome, preco_mensal, qualidade_audio, max_dispositivos) VALUES (?,?,?,?)";
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setDouble(2, p.getPrecoMensal());
            ps.setString(3, p.getQualidadeAudio().name());
            ps.setInt(4, p.getMaxDispositivos());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); p.setId(rs.getInt(1)); return p.getId(); }
        }
    }

    public PlanoDTO buscarPorId(int id) throws SQLException {
        try (Connection c = ConexaoDB.getConexao(); PreparedStatement ps = c.prepareStatement("SELECT * FROM plano WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    public List<PlanoDTO> listarTodos() throws SQLException {
        List<PlanoDTO> lista = new ArrayList<>();
        try (Connection c = ConexaoDB.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM plano ORDER BY preco_mensal")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    static PlanoDTO mapear(ResultSet rs) throws SQLException { return mapear(rs, ""); }

    /** Usado também por AssinaturaDAO (JOIN), cujas colunas do plano vêm com prefixo (ex.: "pl_"). */
    static PlanoDTO mapear(ResultSet rs, String prefixo) throws SQLException {
        PlanoDTO p = new PlanoDTO();
        p.setId(rs.getInt(prefixo + "id"));
        p.setNome(rs.getString(prefixo + "nome"));
        p.setPrecoMensal(rs.getDouble(prefixo + "preco_mensal"));
        p.setQualidadeAudio(QualidadeAudio.valueOf(rs.getString(prefixo + "qualidade_audio")));
        p.setMaxDispositivos(rs.getInt(prefixo + "max_dispositivos"));
        return p;
    }
}
