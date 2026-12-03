package br.edu.streaming.bo;

import br.edu.streaming.dao.ReproducaoDAO;
import br.edu.streaming.dto.MusicaDTO;
import br.edu.streaming.dto.ReproducaoDTO;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReproducaoBO {
    private final ReproducaoDAO dao = new ReproducaoDAO();
    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final CatalogoBO catalogoBO = new CatalogoBO();

    /** Registra uma reprodução. Os segundos ouvidos não podem passar da duração da música. */
    public ReproducaoDTO registrar(int usuarioId, int musicaId, int segundosOuvidos, String dispositivo) throws SQLException, NegocioException {
        usuarioBO.buscar(usuarioId);
        MusicaDTO m = catalogoBO.buscarMusica(musicaId);
        if (segundosOuvidos < 0) throw new NegocioException("Segundos ouvidos não pode ser negativo.");
        if (segundosOuvidos > m.getDuracaoMs() / 1000) throw new NegocioException("Segundos ouvidos maior que a duração da música (" + m.getDuracaoFormatada() + ").");
        ReproducaoDTO r = new ReproducaoDTO();
        r.setUsuarioId(usuarioId);
        r.setMusicaId(musicaId);
        r.setDataHora(LocalDateTime.now());
        r.setSegundosOuvidos(segundosOuvidos);
        r.setDispositivo(dispositivo == null || dispositivo.isBlank() ? "Computador" : dispositivo);
        dao.inserir(r);
        return r;
    }

    public List<ReproducaoDTO> historico(int usuarioId, int limite) throws SQLException { return dao.listarPorUsuario(usuarioId, limite); }
    public long total() throws SQLException { return dao.contarTotal(); }
}
