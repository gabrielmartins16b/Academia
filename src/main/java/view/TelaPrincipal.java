package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tela 2: janela principal com MenuBar (abre ao passar o mouse). */
public class TelaPrincipal extends JFrame {

    private final JMenuBar menuBar = new JMenuBar();

    public TelaPrincipal() {
        setTitle("Sistema de Gestão - Academia");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza a janela na tela

        // 1. Cria os Menus principais
        JMenu menuArquivo = new JMenu("Arquivo");
        JMenu menuCadastros = new JMenu("Cadastros");

        // 2. Cria os itens dentro de cada Menu
        JMenuItem itemTrocar = new JMenuItem("Trocar usuário");
        JMenuItem itemSair = new JMenuItem("Sair");
        JMenuItem itemAlunos = new JMenuItem("Alunos");
        JMenuItem itemInstrutores = new JMenuItem("Instrutores");
        JMenuItem itemModalidades = new JMenuItem("Modalidades");

        // 3. Ações ao clicar nos itens do menu
        itemTrocar.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });
        itemSair.addActionListener(e -> System.exit(0));
        itemAlunos.addActionListener(e -> abrir(new AlunoPanel()));
        itemInstrutores.addActionListener(e -> abrir(new InstrutorPanel()));
        itemModalidades.addActionListener(e -> abrir(new ModalidadePanel()));

        // 4. Monta a hierarquia
        menuArquivo.add(itemTrocar);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);
        menuCadastros.add(itemAlunos);
        menuCadastros.add(itemInstrutores);
        menuCadastros.add(itemModalidades);

        menuBar.add(menuArquivo);
        menuBar.add(menuCadastros);

        // 5. Menus abrem ao passar o mouse (hover)
        ativarHover(menuArquivo);
        ativarHover(menuCadastros);

        // 6. Fixa a MenuBar no topo da janela
        setJMenuBar(menuBar);

        // Tela inicial (boas-vindas)
        setContentPane(boasVindas());
    }

    /** Troca o conteúdo central da janela pela tela escolhida no menu. */
    private void abrir(JPanel tela) {
        setContentPane(tela);
        revalidate();
        repaint();
    }

    /** Faz o menu abrir sozinho quando o mouse entra nele. */
    private void ativarHover(JMenu menu) {
        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                MenuSelectionManager.defaultManager()
                        .setSelectedPath(new MenuElement[]{menuBar, menu, menu.getPopupMenu()});
            }
        });
    }

    private JPanel boasVindas() {
        JPanel p = new JPanel(new GridBagLayout());
        JLabel t = new JLabel("Bem-vindo ao Sistema da Academia");
        t.setFont(t.getFont().deriveFont(Font.BOLD, 26f));
        JLabel s = new JLabel("Passe o mouse em \"Cadastros\" para gerenciar alunos, instrutores e modalidades.");
        JPanel caixa = new JPanel(new GridLayout(2, 1, 0, 10));
        caixa.add(t);
        caixa.add(s);
        p.add(caixa);
        return p;
    }
}
