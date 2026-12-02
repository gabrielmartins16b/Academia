package view;

import controller.LoginController;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Tela 1: Login (View). */
public class TelaLogin extends JFrame {
    private final LoginController controller = new LoginController();
    private final JTextField txtLogin = new JTextField(18);
    private final JPasswordField txtSenha = new JPasswordField(18);
    private final JLabel lblErro = new JLabel(" ");

    public TelaLogin() {
        setTitle("Academia - Login");
        setSize(400, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel titulo = new JLabel("ACADEMIA", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
        lblErro.setForeground(new Color(0xC0392B));
        lblErro.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(btnEntrar); // Enter aciona o botão

        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 10, 6, 10);
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        g.gridy = 0; painel.add(titulo, g);
        g.gridy = 1; painel.add(new JLabel("Usuário"), g);
        g.gridy = 2; painel.add(txtLogin, g);
        g.gridy = 3; painel.add(new JLabel("Senha"), g);
        g.gridy = 4; painel.add(txtSenha, g);
        g.gridy = 5; painel.add(btnEntrar, g);
        g.gridy = 6; painel.add(lblErro, g);

        setContentPane(painel);
    }

    /** A view só repassa o que foi digitado; quem decide é o controller. */
    private void entrar() {
        try {
            String senha = new String(txtSenha.getPassword());
            if (controller.autenticar(txtLogin.getText(), senha)) {
                dispose();
                new TelaPrincipal().setVisible(true);
            } else {
                lblErro.setText("Usuário ou senha inválidos.");
            }
        } catch (IllegalArgumentException ex) {
            lblErro.setText(ex.getMessage());
        } catch (SQLException ex) {
            lblErro.setText("Erro no banco: " + ex.getMessage());
        }
    }
}
