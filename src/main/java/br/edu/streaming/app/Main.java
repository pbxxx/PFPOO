package br.edu.streaming.app;

import br.edu.streaming.bo.*;
import br.edu.streaming.dto.*;
import br.edu.streaming.spotify.SpotifyImporter;
import br.edu.streaming.spotify.SpotifyClient;
import br.edu.streaming.spotify.SpotifyUserAuthorization;
import br.edu.streaming.util.NegocioException;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;


public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final UsuarioBO usuarioBO = new UsuarioBO();
    private static final AssinaturaBO assinaturaBO = new AssinaturaBO();
    private static final CatalogoBO catalogoBO = new CatalogoBO();
    private static final PlaylistBO playlistBO = new PlaylistBO();
    private static final ReproducaoBO reproducaoBO = new ReproducaoBO();
    private static final CurtidaBO curtidaBO = new CurtidaBO();
    private static final RelatorioBO relatorioBO = new RelatorioBO();

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("""

                ===== STREAMING MUSICAL =====
                 1) Listar usuários            7) Curtir / descurtir música
                 2) Cadastrar usuário          8) Playlists (ver, criar, adicionar faixa)
                 3) Assinar plano              9) Relatórios no console
                 4) Cancelar assinatura       10) Gerar relatorio.html (gráficos)
                 5) Buscar músicas            11) Importar catálogo do Spotify
                 6) Registrar reprodução      12) Importar artistas mais ouvidos do meu Spotify 
                 0) Sair
                """);
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1 -> usuarioBO.listar().forEach(System.out::println);
                    case 2 -> cadastrar();
                    case 3 -> assinar();
                    case 4 -> { assinaturaBO.cancelar(lerInt("Id do usuário: ")); System.out.println("Assinatura cancelada."); }
                    case 5 -> buscarMusicas();
                    case 6 -> reproduzir();
                    case 7 -> curtir();
                    case 8 -> playlists();
                    case 9 -> relatorios();
                    case 10 -> { Path p = Path.of("relatorio.html"); new GeradorRelatorioHTML().gerar(p); System.out.println("Gerado: " + p.toAbsolutePath()); }
                    case 11 -> importar();
                    case 12 -> importarMaisOuvidos();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NegocioException e) {
                System.out.println("⚠ " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Erro de banco: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
    }

    private static void cadastrar() throws SQLException, NegocioException {
        UsuarioDTO u = usuarioBO.cadastrar(lerTexto("Nome: "), lerTexto("E-mail: "));
        System.out.println("Criado: " + u);
    }

    private static void assinar() throws SQLException, NegocioException {
        assinaturaBO.listarPlanos().forEach(System.out::println);
        AssinaturaDTO a = assinaturaBO.assinar(lerInt("Id do usuário: "), lerInt("Id do plano: "));
        System.out.println("OK -> " + a);
    }

    private static void buscarMusicas() throws SQLException {
        List<MusicaDTO> lista = catalogoBO.buscarMusicas(lerTexto("Trecho do título: "));
        if (lista.isEmpty()) System.out.println("Nada encontrado.");
        lista.forEach(System.out::println);
    }

    private static void reproduzir() throws SQLException, NegocioException {
        int u = lerInt("Id do usuário: "), m = lerInt("Id da música: ");
        ReproducaoDTO r = reproducaoBO.registrar(u, m, lerInt("Segundos ouvidos: "), lerTexto("Dispositivo (Enter = Computador): "));
        System.out.println("Registrado em " + r.getDataHora() + (r.foiCompleta() ? " (conta como reprodução)" : " (menos de 30 s)"));
    }

    private static void curtir() throws SQLException, NegocioException {
        boolean curtiu = curtidaBO.alternar(lerInt("Id do usuário: "), lerInt("Id da música: "));
        System.out.println(curtiu ? "Música curtida ♥" : "Curtida removida.");
    }

    private static void playlists() throws SQLException, NegocioException {
        int u = lerInt("Id do usuário: ");
        List<PlaylistDTO> lista = playlistBO.listarDoUsuario(u);
        lista.forEach(p -> System.out.println(p));
        System.out.println("a) detalhar  b) criar  c) adicionar faixa  d) remover faixa");
        switch (lerTexto("> ").toLowerCase()) {
            case "a" -> System.out.print(playlistBO.resumo(playlistBO.buscar(lerInt("Id da playlist: "))));
            case "b" -> System.out.println("Criada: " + playlistBO.criar(u, lerTexto("Nome: "), lerTexto("Descrição: "), lerTexto("Pública (s/n): ").equalsIgnoreCase("s")));
            case "c" -> { playlistBO.adicionarMusica(lerInt("Id da playlist: "), lerInt("Id da música: ")); System.out.println("Faixa adicionada."); }
            case "d" -> { playlistBO.removerMusica(lerInt("Id da playlist: "), lerInt("Id da música: ")); System.out.println("Faixa removida."); }
            default -> { }
        }
    }

    private static void relatorios() throws SQLException {
        System.out.print(relatorioBO.formatar("Top 10 músicas", relatorioBO.topMusicas(), "plays"));
        System.out.print(relatorioBO.formatar("Top 10 artistas", relatorioBO.topArtistas(), "plays"));
        System.out.print(relatorioBO.formatar("Reproduções por gênero", relatorioBO.porGenero(), "plays"));
        System.out.print(relatorioBO.formatar("Reproduções por mês", relatorioBO.porMes(), "plays"));
        System.out.print(relatorioBO.formatar("Tempo de escuta (top 10 usuários)", relatorioBO.tempoPorUsuario(), "h"));
        System.out.print(relatorioBO.formatar("Receita mensal por plano (R$)", relatorioBO.receitaPorPlano(), "R$"));
    }

    private static void importar() throws Exception {
        String nomes = lerTexto("Artistas separados por vírgula (Enter = lista padrão): ");
        SpotifyImporter imp = new SpotifyImporter();
        imp.importar(nomes.isBlank() ? List.of("Djavan", "Marisa Monte", "Tim Maia", "Skank") : List.of(nomes.split("\\s*,\\s*")), 3);
        System.out.println("Importação concluída.");
    }

    private static void importarMaisOuvidos() throws Exception {
        System.out.println("Período: 1) últimas 4 semanas  2) últimos 6 meses  3) longo prazo (~1 ano)");
        String periodo = switch (lerTexto("Escolha (padrão 2): ")) {
            case "1" -> "short_term";
            case "3" -> "long_term";
            default -> "medium_term";
        };
        String accessToken = SpotifyUserAuthorization.autorizar();
        new SpotifyImporter(new SpotifyClient(accessToken)).importarMaisOuvidos(periodo, 3);
        System.out.println("Importação dos artistas mais ouvidos concluída.");
    }

    private static int lerInt(String msg) {
        while (true) {
            try { return Integer.parseInt(lerTexto(msg)); }
            catch (NumberFormatException e) { System.out.println("Digite um número."); }
        }
    }

    private static String lerTexto(String msg) { System.out.print(msg); return in.hasNextLine() ? in.nextLine().trim() : ""; }
}
