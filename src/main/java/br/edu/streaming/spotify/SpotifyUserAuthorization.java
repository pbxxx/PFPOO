package br.edu.streaming.spotify;

import br.edu.streaming.util.ConexaoDB;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


public final class SpotifyUserAuthorization {
    private static final String AUTHORIZE_URL = "https://accounts.spotify.com/authorize";
    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final SecureRandom RANDOM = new SecureRandom();

    private SpotifyUserAuthorization() { }

    public static String autorizar() throws IOException, InterruptedException {
        String clientId = ConexaoDB.getProp("spotify.clientId");
        if (clientId.isBlank()) {
            throw new IllegalStateException("Preencha spotify.clientId em db.properties.");
        }

        String state = randomUrlSafe(32);
        String verifier = randomUrlSafe(32);
        String challenge = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(sha256(verifier.getBytes(StandardCharsets.US_ASCII)));
        CompletableFuture<String> authorizationCode = new CompletableFuture<>();

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/callback", exchange -> handleCallback(exchange, state, authorizationCode));
        server.start();

        String redirectUri = "http://127.0.0.1:" + server.getAddress().getPort() + "/callback";
        try {
            String authorizationUrl = AUTHORIZE_URL
                    + "?client_id=" + encode(clientId)
                    + "&response_type=code"
                    + "&redirect_uri=" + encode(redirectUri)
                    + "&scope=" + encode("user-top-read")
                    + "&state=" + encode(state)
                    + "&code_challenge_method=S256"
                    + "&code_challenge=" + encode(challenge);

            System.out.println("Abrindo o Spotify para autorizar o acesso aos artistas mais ouvidos.");
            System.out.println("Se o navegador não abrir, acesse: " + authorizationUrl);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(authorizationUrl));
            }

            String code;
            try {
                code = authorizationCode.get(3, TimeUnit.MINUTES);
            } catch (TimeoutException e) {
                throw new IOException("Tempo esgotado aguardando a autorização do Spotify.", e);
            } catch (java.util.concurrent.ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof IOException ioException) throw ioException;
                throw new IOException("Não foi possível concluir a autorização do Spotify.", cause);
            }
            return trocarCodigoPorToken(clientId, redirectUri, code, verifier);
        } finally {
            server.stop(0);
        }
    }

    private static void handleCallback(
            HttpExchange exchange, String expectedState, CompletableFuture<String> authorizationCode) throws IOException {
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
        if (!expectedState.equals(query.get("state"))) {
            responder(exchange, 400, "A autorização não passou na validação de segurança. Você pode fechar esta página.");
            return;
        }

        String error = query.get("error");
        if (error != null) {
            authorizationCode.completeExceptionally(new IOException("Autorização negada pelo Spotify: " + error));
            responder(exchange, 400, "Autorização negada. Você pode fechar esta página.");
            return;
        }

        String code = query.get("code");
        if (code == null || code.isBlank()) {
            authorizationCode.completeExceptionally(new IOException("O Spotify não retornou um código de autorização."));
            responder(exchange, 400, "Não foi recebido um código de autorização. Você pode fechar esta página.");
            return;
        }

        authorizationCode.complete(code);
        responder(exchange, 200, "Autorização concluída. Volte ao aplicativo.");
    }

    private static String trocarCodigoPorToken(
            String clientId, String redirectUri, String code, String verifier) throws IOException, InterruptedException {
        String body = "client_id=" + encode(clientId)
                + "&grant_type=authorization_code"
                + "&code=" + encode(code)
                + "&redirect_uri=" + encode(redirectUri)
                + "&code_verifier=" + encode(verifier);
        HttpRequest request = HttpRequest.newBuilder(URI.create(TOKEN_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Falha ao trocar o código de autorização do Spotify (HTTP "
                    + response.statusCode() + "). Confira o Client ID e o Redirect URI cadastrado.");
        }

        JsonObject tokenResponse = JsonParser.parseString(response.body()).getAsJsonObject();
        if (!tokenResponse.has("access_token") || tokenResponse.get("access_token").isJsonNull()) {
            throw new IOException("A resposta do Spotify não contém um token de acesso.");
        }
        return tokenResponse.get("access_token").getAsString();
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> values = new HashMap<>();
        if (query == null || query.isBlank()) return values;
        for (String parameter : query.split("&")) {
            String[] pair = parameter.split("=", 2);
            String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = pair.length == 2 ? URLDecoder.decode(pair[1], StandardCharsets.UTF_8) : "";
            values.put(key, value);
        }
        return values;
    }

    private static void responder(HttpExchange exchange, int status, String message) throws IOException {
        byte[] response = ("<!doctype html><html lang=\"pt-BR\"><meta charset=\"UTF-8\"><p>"
                + message + "</p></html>").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(status, response.length);
        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    private static String randomUrlSafe(int byteCount) {
        byte[] random = new byte[byteCount];
        RANDOM.nextBytes(random);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    private static byte[] sha256(byte[] input) throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 não está disponível nesta JVM.", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
