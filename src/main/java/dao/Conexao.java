package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    // >>> AJUSTE AQUI: nome do banco, usuário e senha do MySQL de vocês <<<
    private static final String URL = "jdbc:mysql://localhost:3306/academia";
    private static final String USUARIO = "root";
    private static final String SENHA = "aluno";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
