package br.edu.streaming.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fábrica de conexões JDBC. Lê db.properties do classpath. */
public class ConexaoDB {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConexaoDB.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties não encontrado");
            PROPS.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"), PROPS.getProperty("db.password"));
    }

    public static String getProp(String chave) { return PROPS.getProperty(chave, ""); }
}
