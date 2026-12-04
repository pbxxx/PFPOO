package br.edu.streaming.util;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoDB {
    private static Properties props;

    public static Connection getConexao() throws SQLException {
        Properties config;
        try {
            config = carregarPropriedades();
        } catch (IOException e) {
            throw new SQLException(e.getMessage(), e);
        }

        String url = config.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("Propriedade db.url não configurada em db.properties.");
        }
        return DriverManager.getConnection(url, config.getProperty("db.user"),
                config.getProperty("db.password"));
    }

    public static String getProp(String chave) {
        try {
            return carregarPropriedades().getProperty(chave, "");
        } catch (IOException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private static synchronized Properties carregarPropriedades() throws IOException {
        if (props == null) {
            try (InputStream in = ConexaoDB.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new FileNotFoundException(
                            "db.properties não encontrado. Copie "
                                    + "src/main/resources/db.properties.example para "
                                    + "src/main/resources/db.properties e configure o MySQL.");
                }
                props = new Properties();
                props.load(in);
            }
        }
        return props;
    }
}
