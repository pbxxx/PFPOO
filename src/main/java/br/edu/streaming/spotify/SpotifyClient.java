package br.edu.streaming.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Cliente mínimo da Web API do Spotify (Client Credentials Flow).
 * Atenção: desde fev/2026 apps em Development Mode têm restrições (ex.: search retorna no máx. 10 itens,
 * campos como popularity foram removidos e o dono do app precisa de conta Premium). O código trata campos ausentes.
 */
public class SpotifyClient {
    private static final String API = "https://api.spotify.com/v1";
    private final HttpClient http = HttpClient.newHttpClient();
    private final String clientId;
    private final String clientSecret;
    private String token;

    public SpotifyClient(String clientId, String clientSecret) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private void autenticar() throws IOException, InterruptedException {
        String basic = Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
                .header("Authorization", "Basic " + basic)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) throw new IOException("Falha na autenticação Spotify (" + resp.statusCode() + "): " + resp.body());
        token = JsonParser.parseString(resp.body()).getAsJsonObject().get("access_token").getAsString();
    }

    private JsonObject get(String caminho) throws IOException, InterruptedException {
        if (token == null) autenticar();
        for (int tentativa = 0; tentativa < 3; tentativa++) {
            HttpRequest req = HttpRequest.newBuilder(URI.create(API + caminho)).header("Authorization", "Bearer " + token).GET().build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) return JsonParser.parseString(resp.body()).getAsJsonObject();
            if (resp.statusCode() == 401) { autenticar(); continue; }
            if (resp.statusCode() == 429) {   // limite de requisições: espera o tempo pedido
                long espera = resp.headers().firstValueAsLong("Retry-After").orElse(2);
                Thread.sleep((espera + 1) * 1000);
                continue;
            }
            throw new IOException("Spotify retornou " + resp.statusCode() + " em " + caminho + ": " + resp.body());
        }
        throw new IOException("Spotify: muitas tentativas em " + caminho);
    }

    /** Primeiro artista encontrado pelo nome (ou null). */
    public JsonObject buscarArtista(String nome) throws IOException, InterruptedException {
        String q = URLEncoder.encode(nome, StandardCharsets.UTF_8);
        JsonArray itens = get("/search?type=artist&limit=5&q=" + q).getAsJsonObject("artists").getAsJsonArray("items");
        return itens.isEmpty() ? null : itens.get(0).getAsJsonObject();
    }

    public JsonArray albunsDoArtista(String artistaId) throws IOException, InterruptedException {
        return get("/artists/" + artistaId + "/albums?include_groups=album&limit=20").getAsJsonArray("items");
    }

    public JsonArray faixasDoAlbum(String albumId) throws IOException, InterruptedException {
        return get("/albums/" + albumId + "/tracks?limit=50").getAsJsonArray("items");
    }
}
