package br.edu.streaming.bo;

import br.edu.streaming.dao.AlbumDAO;
import br.edu.streaming.dao.ArtistaDAO;
import br.edu.streaming.dao.GeneroDAO;
import br.edu.streaming.dao.MusicaDAO;
import br.edu.streaming.dto.*;
import br.edu.streaming.util.NegocioException;

import java.sql.SQLException;
import java.util.List;

/** Regras do catálogo (artistas, álbuns, músicas e gêneros). Também usado pelo importador do Spotify. */
public class CatalogoBO {
    private final ArtistaDAO artistaDAO = new ArtistaDAO();
    private final AlbumDAO albumDAO = new AlbumDAO();
    private final MusicaDAO musicaDAO = new MusicaDAO();
    private final GeneroDAO generoDAO = new GeneroDAO();

    // ---------- artistas ----------
    public ArtistaDTO cadastrarArtista(ArtistaDTO a) throws SQLException, NegocioException {
        if (a.getNome() == null || a.getNome().isBlank()) throw new NegocioException("Nome do artista é obrigatório.");
        if (a.getSpotifyId() != null && artistaDAO.buscarPorSpotifyId(a.getSpotifyId()) != null)
            throw new NegocioException("Artista já importado (spotifyId repetido).");
        if (a.getSeguidores() < 0) throw new NegocioException("Seguidores não pode ser negativo.");
        artistaDAO.inserir(a);
        return a;
    }

    public List<ArtistaDTO> listarArtistas() throws SQLException { return artistaDAO.listarTodos(); }
    public List<ArtistaDTO> buscarArtistas(String trecho) throws SQLException { return artistaDAO.buscarPorNome(trecho); }
    public ArtistaDTO buscarArtistaPorSpotifyId(String sid) throws SQLException { return artistaDAO.buscarPorSpotifyId(sid); }

    public void excluirArtista(int id) throws SQLException, NegocioException {
        if (artistaDAO.buscarPorId(id) == null) throw new NegocioException("Artista não encontrado.");
        artistaDAO.excluir(id);
    }

    // ---------- álbuns ----------
    public AlbumDTO cadastrarAlbum(AlbumDTO a) throws SQLException, NegocioException {
        if (a.getArtista() == null || a.getArtista().getId() <= 0) throw new NegocioException("Álbum precisa de um artista já cadastrado.");
        if (a.getTitulo() == null || a.getTitulo().isBlank()) throw new NegocioException("Título do álbum é obrigatório.");
        albumDAO.inserir(a);
        return a;
    }

    public AlbumDTO buscarAlbum(int id) throws SQLException, NegocioException {
        AlbumDTO a = albumDAO.buscarPorId(id);
        if (a == null) throw new NegocioException("Álbum não encontrado.");
        return a;
    }

    public AlbumDTO buscarAlbumPorSpotifyId(String sid) throws SQLException { return albumDAO.buscarPorSpotifyId(sid); }
    public List<AlbumDTO> listarAlbuns() throws SQLException { return albumDAO.listarTodos(); }
    public List<AlbumDTO> listarAlbunsDoArtista(int artistaId) throws SQLException { return albumDAO.listarPorArtista(artistaId); }

    // ---------- músicas ----------
    /** Cadastra a música dentro de um álbum, vincula artistas (1º = principal) e gêneros. */
    public MusicaDTO cadastrarMusica(MusicaDTO m) throws SQLException, NegocioException {
        if (m.getTitulo() == null || m.getTitulo().isBlank()) throw new NegocioException("Título da música é obrigatório.");
        if (m.getDuracaoMs() <= 0) throw new NegocioException("Duração deve ser maior que zero.");
        if (m.getAlbumId() <= 0) throw new NegocioException("Música precisa pertencer a um álbum (composição).");
        if (m.getPopularidade() < 0 || m.getPopularidade() > 100) throw new NegocioException("Popularidade deve estar entre 0 e 100.");
        musicaDAO.inserir(m);
        for (int i = 0; i < m.getArtistas().size(); i++)
            musicaDAO.vincularArtista(m.getId(), m.getArtistas().get(i).getId(), i == 0 ? "PRINCIPAL" : "PARTICIPACAO");
        for (GeneroDTO g : m.getGeneros()) generoDAO.vincularMusica(m.getId(), g.getId());
        return m;
    }

    public MusicaDTO buscarMusica(int id) throws SQLException, NegocioException {
        MusicaDTO m = musicaDAO.buscarPorId(id);
        if (m == null) throw new NegocioException("Música " + id + " não encontrada.");
        return m;
    }

    public MusicaDTO buscarMusicaPorSpotifyId(String sid) throws SQLException { return musicaDAO.buscarPorSpotifyId(sid); }
    public List<MusicaDTO> buscarMusicas(String trecho) throws SQLException { return musicaDAO.buscarPorTitulo(trecho); }
    public List<MusicaDTO> listarMusicas() throws SQLException { return musicaDAO.listarTodos(); }
    public List<MusicaDTO> musicasCurtidas(int usuarioId) throws SQLException { return musicaDAO.listarCurtidasPorUsuario(usuarioId); }

    // ---------- gêneros ----------
    public GeneroDTO obterGenero(String nome) throws SQLException { return generoDAO.buscarOuCriar(nome.trim()); }
    public void vincularGeneroAoArtista(int artistaId, GeneroDTO g) throws SQLException { generoDAO.vincularArtista(artistaId, g.getId()); }
    public List<GeneroDTO> listarGeneros() throws SQLException { return generoDAO.listarTodos(); }
}
