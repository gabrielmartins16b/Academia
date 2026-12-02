package view;

import controller.AlunoController;
import controller.ModalidadeController;
import model.Aluno;
import model.Modalidade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tela 4: Alunos (View). */
public class AlunoPanel extends JPanel {
    private final AlunoController alunoController = new AlunoController();
    private final ModalidadeController modalidadeController = new ModalidadeController();

    private List<Aluno> alunos = new ArrayList<>();
    private List<Modalidade> todasModalidades = new ArrayList<>();
    private final List<JCheckBox> checks = new ArrayList<>(); // um checkbox para cada modalidade
    private Aluno selecionado; // null = cadastrando um novo

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Matrícula", "Nome", "Nascimento", "Telefone", "Modalidades"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField txtMatricula = new JTextField(15);
    private final JTextField txtNome = new JTextField(15);
    private final JTextField txtNascimento = new JTextField(15);
    private final JTextField txtTelefone = new JTextField(15);
    private final JPanel painelChecks = new JPanel(new GridLayout(0, 1));

    public AlunoPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Alunos");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        add(titulo, BorderLayout.NORTH);

        // tabela
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                selecionado = alunos.get(linha);
                preencherFormulario();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // formulário
        txtMatricula.setEditable(false);
        txtNascimento.setToolTipText("dd/mm/aaaa");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Matrícula"));
        form.add(txtMatricula);
        form.add(new JLabel("Nome*"));
        form.add(txtNome);
        form.add(new JLabel("Nascimento"));
        form.add(txtNascimento);
        form.add(new JLabel("Telefone"));
        form.add(txtTelefone);

        // checkboxes das modalidades
        JScrollPane scrollChecks = new JScrollPane(painelChecks);
        scrollChecks.setBorder(new TitledBorder("Modalidades do aluno"));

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

    /** Cria um checkbox para cada modalidade cadastrada no banco. */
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
            alunos = alunoController.listar();
            modelo.setRowCount(0);
            for (Aluno a : alunos) {
                String nascimento = a.getDataNascimento() == null ? ""
                        : a.getDataNascimento().format(AlunoController.FORMATO);
                modelo.addRow(new Object[]{a.getMatricula(), a.getNome(), nascimento, a.getTelefone(),
                        nomesDasModalidades(a.getModalidades())});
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

    /** Joga os dados do aluno selecionado nos campos e marca os checkboxes dele. */
    private void preencherFormulario() {
        txtMatricula.setText(String.valueOf(selecionado.getMatricula()));
        txtNome.setText(selecionado.getNome());
        txtNascimento.setText(selecionado.getDataNascimento() == null ? ""
                : selecionado.getDataNascimento().format(AlunoController.FORMATO));
        txtTelefone.setText(selecionado.getTelefone());

        for (int i = 0; i < todasModalidades.size(); i++) {
            boolean matriculado = false;
            for (Modalidade m : selecionado.getModalidades()) {
                if (m.getCodigo() == todasModalidades.get(i).getCodigo()) matriculado = true;
            }
            checks.get(i).setSelected(matriculado);
        }
    }

    private void novo() {
        tabela.clearSelection();
        selecionado = null;
        txtMatricula.setText("");
        txtNome.setText("");
        txtNascimento.setText("");
        txtTelefone.setText("");
        for (JCheckBox check : checks) check.setSelected(false);
    }

    private void salvar() {
        // a view só junta o que foi marcado; a validação e o salvamento são do controller
        List<Modalidade> escolhidas = new ArrayList<>();
        for (int i = 0; i < checks.size(); i++) {
            if (checks.get(i).isSelected()) escolhidas.add(todasModalidades.get(i));
        }
        try {
            alunoController.salvar(selecionado, txtNome.getText(), txtNascimento.getText(),
                    txtTelefone.getText(), escolhidas);
            carregarTabela();
            novo();
            JOptionPane.showMessageDialog(this, "Aluno salvo com sucesso!");
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
        } catch (SQLException e) {
            erro("Erro ao salvar: " + e.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) {
            aviso("Selecione um aluno na tabela.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Excluir o aluno \"" + selecionado.getNome() + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            alunoController.excluir(selecionado);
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
