package view;

import controller.ModalidadeController;
import model.Modalidade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tela 3: Modalidades (View). */
public class ModalidadePanel extends JPanel {
    private final ModalidadeController controller = new ModalidadeController();
    private List<Modalidade> modalidades = new ArrayList<>();
    private Modalidade selecionado; // null = cadastrando uma nova

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Nome", "Valor mensal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField txtCodigo = new JTextField(15);
    private final JTextField txtNome = new JTextField(15);
    private final JTextField txtValor = new JTextField(15);

    public ModalidadePanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Modalidades");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        add(titulo, BorderLayout.NORTH);

        // tabela
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                selecionado = modalidades.get(linha);
                txtCodigo.setText(String.valueOf(selecionado.getCodigo()));
                txtNome.setText(selecionado.getNome());
                txtValor.setText(String.valueOf(selecionado.getValorMensal()));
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
        form.add(new JLabel("Valor mensal*"));
        form.add(txtValor);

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

        JPanel lateral = new JPanel(new BorderLayout(0, 15));
        lateral.setPreferredSize(new Dimension(340, 0));
        lateral.add(form, BorderLayout.NORTH);
        lateral.add(botoes, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);

        carregarTabela();
    }

    private void carregarTabela() {
        try {
            modalidades = controller.listar();
            modelo.setRowCount(0);
            for (Modalidade m : modalidades) {
                modelo.addRow(new Object[]{m.getCodigo(), m.getNome(), String.format("R$ %.2f", m.getValorMensal())});
            }
        } catch (SQLException e) {
            erro("Erro ao carregar: " + e.getMessage());
        }
    }

    private void novo() {
        tabela.clearSelection();
        selecionado = null;
        txtCodigo.setText("");
        txtNome.setText("");
        txtValor.setText("");
    }

    private void salvar() {
        try {
            controller.salvar(selecionado, txtNome.getText(), txtValor.getText());
            carregarTabela();
            novo();
            JOptionPane.showMessageDialog(this, "Modalidade salva com sucesso!");
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
        } catch (SQLException e) {
            erro("Erro ao salvar: " + e.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) {
            aviso("Selecione uma modalidade na tabela.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Excluir \"" + selecionado.getNome() + "\"?\nOs vínculos com alunos e instrutores também serão removidos.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            controller.excluir(selecionado);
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
