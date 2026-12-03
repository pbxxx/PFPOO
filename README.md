# Streaming Musical (Java + MySQL)

Projeto de banco de dados: catálogo musical, usuários Free/Premium, planos, playlists, curtidas e histórico
de reproduções, com persistência em camadas **DTO / DAO / BO** e relatórios com gráficos.

## Como executar
1. Requisitos: JDK 17+, Maven e MySQL 8.
2. Criar e popular o banco (o `schema.sql` recria o banco `streaming_musical`):
   ```
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/dados.sql
   ```
3. Criar a configuração local a partir do exemplo e preencher os dados do MySQL:
   ```
   Copy-Item src/main/resources/db.properties.example src/main/resources/db.properties
   ```
   O arquivo `db.properties` é local e não deve ser enviado ao Git. Para importar do Spotify,
   preencha `spotify.clientId`. O `spotify.clientSecret` é usado somente pela importação de catálogo
   sem login do usuário.
4. Rodar o menu:
   ```
   mvn compile exec:java
   ```
   No Windows, se os acentos aparecerem errados: `chcp 65001` antes de rodar.
5. Opção **10** do menu gera `relatorio.html` (abra no navegador; usa Chart.js via CDN).
   Um exemplo pronto está em `docs/relatorio_exemplo.html`.

## Importar catálogo do Spotify (opcional)
Crie um app em [Spotify Developer Dashboard](https://developer.spotify.com/dashboard) e configure
`spotify.clientId` em `db.properties`.

- Opção **11**: busca artistas pelos nomes informados usando Client Credentials; requer também
  `spotify.clientSecret`.
- Opção **12**: importa os artistas mais ouvidos da conta Spotify que autorizar o aplicativo.
  Cadastre no app o Redirect URI `http://127.0.0.1/callback`; o programa usa Authorization Code
  com PKCE e solicita somente o escopo `user-top-read`. O Spotify abre no navegador para o usuário
  consentir. Cada artista importado traz até 3 álbuns e suas faixas.

Para criar dados de uso de demonstração vinculados às faixas importadas, execute
`sql/atividade_spotify.sql` **depois** da opção 12. O script cria 40 usuários (28 Premium e 12 Free),
assinaturas para os Premium e 4.500 reproduções aleatórias nas músicas do Spotify. Ao executar
novamente, remove apenas os usuários com e-mail `demo.spotify.*@example.invalid` e recria seus dados;
o catálogo importado não é apagado. Essa atividade é simulada e não representa o histórico real de
escuta das contas Spotify.

Desde fev/2026, apps em Development Mode têm restrições (o dono do app precisa de conta Premium, a busca devolve
no máximo 10 itens e alguns campos, como popularity, não vêm). O importador trata esses campos como opcionais.
O banco já vem populado pelo `dados.sql`, então a importação não é necessária para a apresentação.

## Estrutura
- `sql/` esquema, carga inicial (`dados.sql`) e o gerador (`gerar_dados.py`, semente fixa)
- `docs/` diagramas PlantUML (classes e ER) e PNGs
- `src/main/java/br/edu/streaming/`
  - `dto/` objetos de transferência (herança: `UsuarioDTO` → `UsuarioFreeDTO` / `UsuarioPremiumDTO`)
  - `dao/` acesso JDBC (um DAO por entidade + `RelatorioDAO`)
  - `bo/` regras de negócio e validações
  - `spotify/` cliente e importador da API
  - `app/` menu (`Main`) e gerador de gráficos (`GeradorRelatorioHTML`)

## Observações sobre os dados de exemplo
Catálogo, usuários, assinaturas e reproduções do `dados.sql` são simulados. Durações e datas de lançamento
das faixas são aproximadas.
