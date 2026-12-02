package dao;

import model.Aluno;
import model.Modalidade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO {

    public void inserir(Aluno a) throws SQLException {
        String sql = "INSERT INTO aluno (nome, data_nascimento, telefone) VALUES (?, ?, ?)";
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false); // aluno + modalidades salvos juntos (ou nada é salvo)
            try {
                int matricula;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, a.getNome());
                    ps.setDate(2, a.getDataNascimento() == null ? null : Date.valueOf(a.getDataNascimento()));
                    ps.setString(3, a.getTelefone());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        matricula = rs.getInt(1);
                    }
                }
                salvarModalidades(c, matricula, a.getModalidades());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void atualizar(Aluno a) throws SQLException {
        String sql = "UPDATE aluno SET nome = ?, data_nascimento = ?, telefone = ? WHERE matricula = ?";
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, a.getNome());
                    ps.setDate(2, a.getDataNascimento() == null ? null : Date.valueOf(a.getDataNascimento()));
                    ps.setString(3, a.getTelefone());
                    ps.setInt(4, a.getMatricula());
                    ps.executeUpdate();
                }
                apagar(c, "DELETE FROM aluno_modalidade WHERE matricula = ?", a.getMatricula());
                salvarModalidades(c, a.getMatricula(), a.getModalidades());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void excluir(int matricula) throws SQLException {
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                apagar(c, "DELETE FROM aluno_modalidade WHERE matricula = ?", matricula);
                apagar(c, "DELETE FROM aluno WHERE matricula = ?", matricula);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Aluno> listar() throws SQLException {
        List<Aluno> lista = new ArrayList<>();
        try (Connection c = Conexao.getConnection()) {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM aluno ORDER BY nome")) {
                while (rs.next()) {
                    Aluno a = new Aluno();
                    a.setMatricula(rs.getInt("matricula"));
                    a.setNome(rs.getString("nome"));
                    Date d = rs.getDate("data_nascimento");
                    if (d != null) a.setDataNascimento(d.toLocalDate());
                    a.setTelefone(rs.getString("telefone"));
                    lista.add(a);
                }
            }
            // para cada aluno, busca as modalidades em que ele está matriculado
            for (Aluno a : lista) {
                a.setModalidades(buscarModalidades(c, a.getMatricula()));
            }
        }
        return lista;
    }

    private List<Modalidade> buscarModalidades(Connection c, int matricula) throws SQLException {
        List<Modalidade> lista = new ArrayList<>();
        String sql = "SELECT m.codigo, m.nome, m.valor_mensal FROM modalidade m "
                + "JOIN aluno_modalidade am ON am.codigo_modalidade = m.codigo "
                + "WHERE am.matricula = ? ORDER BY m.nome";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Modalidade(rs.getInt("codigo"), rs.getString("nome"), rs.getDouble("valor_mensal")));
                }
            }
        }
        return lista;
    }

    private void salvarModalidades(Connection c, int matricula, List<Modalidade> lista) throws SQLException {
        String sql = "INSERT INTO aluno_modalidade (matricula, codigo_modalidade) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Modalidade m : lista) {
                ps.setInt(1, matricula);
                ps.setInt(2, m.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    private void apagar(Connection c, String sql, int valor) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, valor);
            ps.executeUpdate();
        }
    }
}
