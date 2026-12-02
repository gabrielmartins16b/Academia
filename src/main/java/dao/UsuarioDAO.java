package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    /** Retorna true se login e senha existirem na tabela usuario (a senha é comparada com SHA2). */
    public boolean autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE login = ? AND senha = SHA2(?, 256)";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
