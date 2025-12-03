package org.clinica.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data

public class ConexaoDB {
    private static final String URL = "jdbc:postgresql://localhost:5432/clinica_db"; // Altere se necessário
    private static final String USER = "seu_usuario_pg"; // Altere
    private static final String PASSWORD = "sua_senha_pg"; // Altere

    public static Connection getConnection() throws SQLException {
        try {
            // Opcional, mas boa prática para garantir que o driver seja carregado
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC do PostgreSQL não encontrado.");
            throw new SQLException(e);
        }
    }
}