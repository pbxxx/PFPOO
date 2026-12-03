package br.edu.streaming.dao;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
interface PreparedStatementBinder {
    void bind(PreparedStatement statement) throws SQLException;
}
