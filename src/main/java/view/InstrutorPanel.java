package view;

import controller.InstrutorController;
import controller.ModalidadeController;
import model.Instrutor;
import model.Modalidade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tela 5: Instrutores (View). */
public class InstrutorPanel extends JPanel {
    private final InstrutorController instrutorController = new InstrutorController();
    private final ModalidadeController modalidadeController = new ModalidadeController();

    private List<Instrutor> instrutores = new ArrayList<>();
    private List<Modalidade> todasModalidades = new ArrayList<>();
    private final List<JCheckBox> checks = new ArrayList<>(); // um checkbox para cada modalidade
    private Instrutor selecionado; // null = cadastrando um novo

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Nome", "Especialização", "Modalidades"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField txtCodigo = new JTextField(15);
    private final JTextField txtNome = new JTextField(15);
    private final JTextField txtEspecializacao = new JTextField(15);
    private final JPanel painelChecks = new JPanel(new GridLayout(0, 1));

    public InstrutorPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Instrutores");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        add(titulo, BorderLayout.NORTH);

        // tabela
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                selecionado = instrutores.get(linha);
                preencherFormulario();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // formulário
        txtCodigo.setEditable(false);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Código"));
        form.add(txtCodigo);
        form.add(new JLabel("Nome*"));
        form.add(txtNome);
        form.add(new JLabel("Especialização"));
        form.add(txtEspecializacao);

        // checkboxes das modalidades
        JScrollPane scrollChecks = new JScrollPane(painelChecks);
        scrollChecks.setBorder(new TitledBorder("Modalidades que leciona"));

        // botões
        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        btnNovo.addActionListener(e -> novo());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);

        JPanel lateral = new JPanel(new BorderLayout(0, 10));
        lateral.setPreferredSize(new Dimension(360, 0));
        lateral.add(form, BorderLayout.NORTH);
        lateral.add(scrollChecks, BorderLayout.CENTER);
        lateral.add(botoes, BorderLayout.SOUTH);
        add(lateral, BorderLayout.EAST);

        carregarModalidades();
        carregarTabela();
    }

    private void carregarModalidades() {
        try {
            todasModalidades = modalidadeController.listar();
            painelChecks.removeAll();
            checks.clear();
            for (Modalidade m : todasModalidades) {
                JCheckBox check = new JCheckBox(m.getNome());
                checks.add(check);
                painelChecks.add(check);
            }
        } catch (SQLException e) {
            erro("Erro ao carregar modalidades: " + e.getMessage());
        }
    }

    private void carregarTabela() {
        try {
            instrutores = instrutorController.listar();
            modelo.setRowCount(0);
            for (Instrutor i : instrutores) {
                modelo.addRow(new Object[]{i.getCodigo(), i.getNome(), i.getEspecializacao(),
                        nomesDasModalidades(i.getModalidades())});
            }
        } catch (SQLException e) {
            erro("Erro ao carregar: " + e.getMessage());
        }
    }

    private String nomesDasModalidades(List<Modalidade> lista) {
        List<String> nomes = new ArrayList<>();
        for (Modalidade m : lista) nomes.add(m.getNome());
        return String.join(", ", nomes);
    }

    private void preencherFormulario() {
        txtCodigo.setText(String.valueOf(selecionado.getCodigo()));
        txtNome.setText(selecionado.getNome());
        txtEspecializacao.setText(selecionado.getEspecializacao());

        for (int i = 0; i < todasModalidades.size(); i++) {
            boolean leciona = false;
            for (Modalidade m : selecionado.getModalidades()) {
                if (m.getCodigo() == todasModalidades.get(i).getCodigo()) leciona = true;
            }
            checks.get(i).setSelected(leciona);
        }
    }

    private void novo() {
        tabela.clearSelection();
        selecionado = null;
        txtCodigo.setText("");
        txtNome.setText("");
        txtEspecializacao.setText("");
        for (JCheckBox check : checks) check.setSelected(false);
    }

    private void salvar() {
        List<Modalidade> escolhidas = new ArrayList<>();
        for (int i = 0; i < checks.size(); i++) {
            if (checks.get(i).isSelected()) escolhidas.add(todasModalidades.get(i));
        }
        try {
            instrutorController.salvar(selecionado, txtNome.getText(), txtEspecializacao.getText(), escolhidas);
            carregarTabela();
            novo();
            JOptionPane.showMessageDialog(this, "Instrutor salvo com sucesso!");
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
        } catch (SQLException e) {
            erro("Erro ao salvar: " + e.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) {
            aviso("Selecione um instrutor na tabela.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Excluir o instrutor \"" + selecionado.getNome() + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            instrutorController.excluir(selecionado);
            carregarTabela();
            novo();
        } catch (SQLException e) {
            erro("Erro ao excluir: " + e.getMessage());
        }
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
