package dao;

import model.Modalidade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModalidadeDAO {

    public void inserir(Modalidade m) throws SQLException {
        String sql = "INSERT INTO modalidade (nome, valor_mensal) VALUES (?, ?)";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            ps.setDouble(2, m.getValorMensal());
            ps.executeUpdate();
        }
    }

    public void atualizar(Modalidade m) throws SQLException {
        String sql = "UPDATE modalidade SET nome = ?, valor_mensal = ? WHERE codigo = ?";
        try (Connection c = Conexao.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            ps.setDouble(2, m.getValorMensal());
            ps.setInt(3, m.getCodigo());
            ps.executeUpdate();
        }
    }

    /** Remove primeiro os vínculos com alunos e instrutores e depois a modalidade. */
    public void excluir(int codigo) throws SQLException {
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                apagar(c, "DELETE FROM aluno_modalidade WHERE codigo_modalidade = ?", codigo);
                apagar(c, "DELETE FROM instrutor_modalidade WHERE codigo_modalidade = ?", codigo);
                apagar(c, "DELETE FROM modalidade WHERE codigo = ?", codigo);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Modalidade> listar() throws SQLException {
        List<Modalidade> lista = new ArrayList<>();
        String sql = "SELECT codigo, nome, valor_mensal FROM modalidade ORDER BY nome";
        try (Connection c = Conexao.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Modalidade(rs.getInt("codigo"), rs.getString("nome"), rs.getDouble("valor_mensal")));
            }
        }
        return lista;
    }

    private void apagar(Connection c, String sql, int codigo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            ps.executeUpdate();
        }
    }
}
