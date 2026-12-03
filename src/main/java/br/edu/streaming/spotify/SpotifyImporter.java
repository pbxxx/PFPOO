package br.edu.streaming.spotify;

import br.edu.streaming.bo.CatalogoBO;
import br.edu.streaming.dto.*;
import br.edu.streaming.util.ConexaoDB;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.time.LocalDate;
import java.util.*;


public class SpotifyImporter {
    private final SpotifyClient client;
    private final CatalogoBO bo = new CatalogoBO();

    public SpotifyImporter() {
        String id = ConexaoDB.getProp("spotify.clientId");
        String secret = ConexaoDB.getProp("spotify.clientSecret");
        if (id.isBlank() || secret.isBlank())
            throw new IllegalStateException("Preencha spotify.clientId e spotify.clientSecret em db.properties.");
        this.client = new SpotifyClient(id, secret);
    }

    public SpotifyImporter(SpotifyClient client) {
        this.client = Objects.requireNonNull(client);
    }

    public static void main(String[] args) throws Exception {
        List<String> nomes = args.length > 0 ? Arrays.asList(args)
                : List.of("Djavan", "Marisa Monte", "Tim Maia", "Skank", "Charlie Brown Jr.", "Anitta");
        new SpotifyImporter().importar(nomes, 3);
    }

    public void importar(List<String> nomesArtistas, int maxAlbunsPorArtista) throws Exception {
        for (String nome : nomesArtistas) {
            JsonObject a = client.buscarArtista(nome);
            if (a == null) { System.out.println("Não encontrado no Spotify: " + nome); continue; }
            importarArtista(a, maxAlbunsPorArtista);
        }
    }

    public void importarMaisOuvidos(String periodo, int maxAlbunsPorArtista) throws Exception {
        JsonArray artistas = client.artistasMaisOuvidos(periodo);
        if (artistas.isEmpty()) {
            System.out.println("O Spotify não retornou artistas para esse período.");
            return;
        }
        for (JsonElement element : artistas) {
            importarArtista(element.getAsJsonObject(), maxAlbunsPorArtista);
        }
    }

    private void importarArtista(JsonObject artistaSpotify, int maxAlbunsPorArtista) throws Exception {
        ArtistaDTO artista = obterOuCriarArtista(artistaSpotify);
        List<GeneroDTO> generos = generosDe(artistaSpotify, artista);
        System.out.println("Artista: " + artista.getNome());

        Set<String> titulosVistos = new HashSet<>();
        int importados = 0;
        for (JsonElement element : client.albunsDoArtista(str(artistaSpotify, "id"))) {
            if (importados >= maxAlbunsPorArtista) break;
            JsonObject album = element.getAsJsonObject();
            if (!titulosVistos.add(str(album, "name").toLowerCase())) continue;
            importarAlbum(album, artista, generos);
            importados++;
        }
    }

    private void importarAlbum(JsonObject alb, ArtistaDTO artista, List<GeneroDTO> generos) throws Exception {
        if (bo.buscarAlbumPorSpotifyId(str(alb, "id")) != null) { System.out.println("  (já existe) " + str(alb, "name")); return; }
        AlbumDTO album = new AlbumDTO();
        album.setArtista(artista);
        album.setTitulo(str(alb, "name"));
        album.setDataLancamento(parseData(str(alb, "release_date")));
        JsonArray imgs = alb.has("images") ? alb.getAsJsonArray("images") : new JsonArray();
        if (!imgs.isEmpty()) album.setCapaUrl(str(imgs.get(0).getAsJsonObject(), "url"));
        album.setSpotifyId(str(alb, "id"));
        bo.cadastrarAlbum(album);
        System.out.println("  Álbum: " + album.getTitulo());

        for (JsonElement fe : client.faixasDoAlbum(album.getSpotifyId())) {
            JsonObject f = fe.getAsJsonObject();
            MusicaDTO m = new MusicaDTO();
            m.setAlbumId(album.getId());
            m.setTitulo(str(f, "name"));
            m.setDuracaoMs(f.get("duration_ms").getAsInt());
            m.setNumeroFaixa(f.get("track_number").getAsInt());
            m.setExplicita(f.has("explicit") && f.get("explicit").getAsBoolean());
            m.setPopularidade(f.has("popularity") ? f.get("popularity").getAsInt() : 0);
            m.setSpotifyId(str(f, "id"));
            m.getArtistas().add(artista);
            for (JsonElement ae : f.getAsJsonArray("artists")) {
                JsonObject ao = ae.getAsJsonObject();
                if (str(ao, "id").equals(artista.getSpotifyId())) continue;
                ArtistaDTO outro = obterOuCriarArtista(ao);
                m.getArtistas().add(outro);
            }
            m.getGeneros().addAll(generos);
            bo.cadastrarMusica(m);
        }
    }

    private ArtistaDTO obterOuCriarArtista(JsonObject obj) throws Exception {
        ArtistaDTO existente = bo.buscarArtistaPorSpotifyId(str(obj, "id"));
        if (existente != null) return existente;
        ArtistaDTO a = new ArtistaDTO();
        a.setNome(str(obj, "name"));
        a.setSpotifyId(str(obj, "id"));
        if (obj.has("followers") && obj.get("followers").isJsonObject()) a.setSeguidores(obj.getAsJsonObject("followers").get("total").getAsInt());
        return bo.cadastrarArtista(a);
    }

    private List<GeneroDTO> generosDe(JsonObject a, ArtistaDTO artista) throws Exception {
        List<GeneroDTO> lista = new ArrayList<>();
        if (a.has("genres")) {
            for (JsonElement g : a.getAsJsonArray("genres")) {
                GeneroDTO gd = bo.obterGenero(g.getAsString());
                bo.vincularGeneroAoArtista(artista.getId(), gd);
                lista.add(gd);
            }
        }
        return lista;
    }

    private static String str(JsonObject o, String chave) { return o.has(chave) && !o.get(chave).isJsonNull() ? o.get(chave).getAsString() : null; }


    private static LocalDate parseData(String s) {
        if (s == null) return null;
        String[] p = s.split("-");
        return LocalDate.of(Integer.parseInt(p[0]), p.length > 1 ? Integer.parseInt(p[1]) : 1, p.length > 2 ? Integer.parseInt(p[2]) : 1);
    }
}
