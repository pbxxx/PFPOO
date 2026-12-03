package br.edu.streaming.bo;

import br.edu.streaming.dao.AssinaturaDAO;
import br.edu.streaming.dao.UsuarioDAO;
import br.edu.streaming.dto.*;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;


public class UsuarioBO {
    private final UsuarioDAO dao = new UsuarioDAO();
    private final AssinaturaDAO assinaturaDAO = new AssinaturaDAO();

    public UsuarioDTO cadastrar(String nome, String email) throws SQLException, NegocioException {
        if (nome == null || nome.trim().length() < 3) throw new NegocioException("Nome deve ter ao menos 3 caracteres.");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) throw new NegocioException("E-mail inválido.");
        if (dao.buscarPorEmail(email) != null) throw new NegocioException("Já existe usuário com este e-mail.");
        UsuarioFreeDTO u = new UsuarioFreeDTO();
        u.setNome(nome.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setDataCadastro(LocalDate.now());
        dao.inserir(u);
        return u;
    }

    public UsuarioDTO buscar(int id) throws SQLException, NegocioException {
        UsuarioDTO u = dao.buscarPorId(id);
        if (u == null) throw new NegocioException("Usuário " + id + " não encontrado.");
        if (u instanceof UsuarioPremiumDTO p) p.setAssinaturaAtiva(assinaturaDAO.buscarAtivaPorUsuario(id));
        return u;
    }

    public List<UsuarioDTO> listar() throws SQLException { return dao.listarTodos(); }


    public UsuarioPremiumDTO promoverParaPremium(UsuarioDTO atual) throws SQLException {
        UsuarioPremiumDTO p = new UsuarioPremiumDTO();
        p.setId(atual.getId());
        p.setNome(atual.getNome());
        p.setEmail(atual.getEmail());
        p.setDataCadastro(atual.getDataCadastro());
        dao.atualizar(p);
        return p;
    }


    public void rebaixarParaFree(UsuarioDTO atual) throws SQLException {
        UsuarioFreeDTO f = new UsuarioFreeDTO();
        f.setId(atual.getId());
        f.setNome(atual.getNome());
        f.setEmail(atual.getEmail());
        f.setDataCadastro(atual.getDataCadastro());
        dao.atualizar(f);
    }

    public void excluir(int id) throws SQLException, NegocioException {
        buscar(id);
        dao.excluir(id);
    }
}
