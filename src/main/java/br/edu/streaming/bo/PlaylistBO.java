package br.edu.streaming.bo;

import br.edu.streaming.dao.PlaylistDAO;
import br.edu.streaming.dto.MusicaDTO;
import br.edu.streaming.dto.PlaylistDTO;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PlaylistBO {
    private final PlaylistDAO dao = new PlaylistDAO();
    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final CatalogoBO catalogoBO = new CatalogoBO();
    private static final int MAX_FAIXAS_FREE = 50;

    public PlaylistDTO criar(int usuarioId, String nome, String descricao, boolean publica) throws SQLException, NegocioException {
        usuarioBO.buscar(usuarioId);
        if (nome == null || nome.isBlank()) throw new NegocioException("Nome da playlist é obrigatório.");
        PlaylistDTO p = new PlaylistDTO();
        p.setUsuarioId(usuarioId);
        p.setNome(nome.trim());
        p.setDescricao(descricao);
        p.setPublica(publica);
        p.setDataCriacao(LocalDate.now());
        dao.inserir(p);
        return p;
    }

    public PlaylistDTO buscar(int id) throws SQLException, NegocioException {
        PlaylistDTO p = dao.buscarPorId(id);
        if (p == null) throw new NegocioException("Playlist " + id + " não encontrada.");
        return p;
    }

    public List<PlaylistDTO> listarDoUsuario(int usuarioId) throws SQLException { return dao.listarPorUsuario(usuarioId); }

    /** Regras: sem duplicata, posição = última + 1, usuário Free limitado a 50 faixas. */
    public void adicionarMusica(int playlistId, int musicaId) throws SQLException, NegocioException {
        PlaylistDTO p = buscar(playlistId);
        catalogoBO.buscarMusica(musicaId);
        if (dao.contem(playlistId, musicaId)) throw new NegocioException("A música já está na playlist.");
        if (usuarioBO.buscar(p.getUsuarioId()) instanceof br.edu.streaming.dto.UsuarioFreeDTO && p.getMusicas().size() >= MAX_FAIXAS_FREE)
            throw new NegocioException("Usuários Free podem ter no máximo " + MAX_FAIXAS_FREE + " faixas por playlist.");
        dao.adicionarMusica(playlistId, musicaId, dao.proximaPosicao(playlistId));
    }

    public void removerMusica(int playlistId, int musicaId) throws SQLException, NegocioException {
        buscar(playlistId);
        if (!dao.contem(playlistId, musicaId)) throw new NegocioException("A música não está na playlist.");
        dao.removerMusica(playlistId, musicaId);
    }

    public void excluir(int playlistId) throws SQLException, NegocioException {
        buscar(playlistId);
        dao.excluir(playlistId);
    }

    public String resumo(PlaylistDTO p) {
        long min = p.getDuracaoTotalMs() / 60000;
        StringBuilder sb = new StringBuilder(p.toString()).append(" - ").append(min).append(" min\n");
        int i = 1;
        for (MusicaDTO m : p.getMusicas()) sb.append(String.format("   %2d. %s%n", i++, m));
        return sb.toString();
    }
}
