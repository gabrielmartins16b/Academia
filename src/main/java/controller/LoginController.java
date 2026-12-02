package controller;

import dao.UsuarioDAO;

import java.sql.SQLException;

/** Controller do login: valida o que foi digitado e consulta o DAO. */
public class LoginController {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public boolean autenticar(String login, String senha) throws SQLException {
        if (login == null || login.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Informe usuário e senha.");
        }
        return usuarioDAO.autenticar(login.trim(), senha);
    }
}
