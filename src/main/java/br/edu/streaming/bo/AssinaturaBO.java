package br.edu.streaming.bo;

import br.edu.streaming.dao.AssinaturaDAO;
import br.edu.streaming.dao.PlanoDAO;
import br.edu.streaming.dto.*;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AssinaturaBO {
    private final AssinaturaDAO dao = new AssinaturaDAO();
    private final PlanoDAO planoDAO = new PlanoDAO();
    private final UsuarioBO usuarioBO = new UsuarioBO();

    public List<PlanoDTO> listarPlanos() throws SQLException { return planoDAO.listarTodos(); }

    /** Assina um plano: usuário vira Premium e ganha uma assinatura ATIVA. Só pode haver uma ativa por usuário. */
    public AssinaturaDTO assinar(int usuarioId, int planoId) throws SQLException, NegocioException {
        UsuarioDTO u = usuarioBO.buscar(usuarioId);
        PlanoDTO plano = planoDAO.buscarPorId(planoId);
        if (plano == null) throw new NegocioException("Plano não encontrado.");
        if (dao.buscarAtivaPorUsuario(usuarioId) != null) throw new NegocioException("Usuário já possui assinatura ativa. Cancele antes de trocar.");
        if (u instanceof UsuarioFreeDTO) usuarioBO.promoverParaPremium(u);
        AssinaturaDTO a = new AssinaturaDTO();
        a.setUsuarioId(usuarioId);
        a.setPlano(plano);
        a.setDataInicio(LocalDate.now());
        a.setStatus(StatusAssinatura.ATIVA);
        dao.inserir(a);
        return a;
    }

    public void cancelar(int usuarioId) throws SQLException, NegocioException {
        AssinaturaDTO ativa = dao.buscarAtivaPorUsuario(usuarioId);
        if (ativa == null) throw new NegocioException("Usuário não tem assinatura ativa.");
        dao.atualizarStatus(ativa.getId(), StatusAssinatura.CANCELADA, LocalDate.now());
        usuarioBO.rebaixarParaFree(usuarioBO.buscar(usuarioId));
    }

    public List<AssinaturaDTO> historico(int usuarioId) throws SQLException { return dao.listarPorUsuario(usuarioId); }
}
