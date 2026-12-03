package br.edu.streaming.bo;

import br.edu.streaming.dao.CurtidaDAO;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;

public class CurtidaBO {
    private final CurtidaDAO dao = new CurtidaDAO();
    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final CatalogoBO catalogoBO = new CatalogoBO();


    public boolean alternar(int usuarioId, int musicaId) throws SQLException, NegocioException {
        usuarioBO.buscar(usuarioId);
        catalogoBO.buscarMusica(musicaId);
        if (dao.existe(usuarioId, musicaId)) { dao.excluir(usuarioId, musicaId); return false; }
        dao.inserir(usuarioId, musicaId);
        return true;
    }
}
