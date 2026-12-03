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
   preencha também `spotify.clientId` e `spotify.clientSecret` nesse arquivo.
4. Rodar o menu:
   ```
   mvn compile exec:java
   ```
   No Windows, se os acentos aparecerem errados: `chcp 65001` antes de rodar.
5. Opção **10** do menu gera `relatorio.html` (abra no navegador; usa Chart.js via CDN).
   Um exemplo pronto está em `docs/relatorio_exemplo.html`.

## Importar catálogo do Spotify (opcional)
Preencha `spotify.clientId` e `spotify.clientSecret` em `db.properties` (crie um app em
developer.spotify.com/dashboard) e use a opção 11 do menu ou `br.edu.streaming.spotify.SpotifyImporter`.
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
