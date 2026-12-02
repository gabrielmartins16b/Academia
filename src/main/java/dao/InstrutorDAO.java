package dao;

import model.Instrutor;
import model.Modalidade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstrutorDAO {

    public void inserir(Instrutor i) throws SQLException {
        String sql = "INSERT INTO instrutor (nome, especializacao) VALUES (?, ?)";
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                int codigo;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, i.getNome());
                    ps.setString(2, i.getEspecializacao());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        codigo = rs.getInt(1);
                    }
                }
                salvarModalidades(c, codigo, i.getModalidades());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void atualizar(Instrutor i) throws SQLException {
        String sql = "UPDATE instrutor SET nome = ?, especializacao = ? WHERE codigo = ?";
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, i.getNome());
                    ps.setString(2, i.getEspecializacao());
                    ps.setInt(3, i.getCodigo());
                    ps.executeUpdate();
                }
                apagar(c, "DELETE FROM instrutor_modalidade WHERE codigo_instrutor = ?", i.getCodigo());
                salvarModalidades(c, i.getCodigo(), i.getModalidades());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void excluir(int codigo) throws SQLException {
        try (Connection c = Conexao.getConnection()) {
            c.setAutoCommit(false);
            try {
                apagar(c, "DELETE FROM instrutor_modalidade WHERE codigo_instrutor = ?", codigo);
                apagar(c, "DELETE FROM instrutor WHERE codigo = ?", codigo);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Instrutor> listar() throws SQLException {
        List<Instrutor> lista = new ArrayList<>();
        try (Connection c = Conexao.getConnection()) {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM instrutor ORDER BY nome")) {
                while (rs.next()) {
                    Instrutor i = new Instrutor();
                    i.setCodigo(rs.getInt("codigo"));
                    i.setNome(rs.getString("nome"));
                    i.setEspecializacao(rs.getString("especializacao"));
                    lista.add(i);
                }
            }
            for (Instrutor i : lista) {
                i.setModalidades(buscarModalidades(c, i.getCodigo()));
            }
        }
        return lista;
    }

    private List<Modalidade> buscarModalidades(Connection c, int codigoInstrutor) throws SQLException {
        List<Modalidade> lista = new ArrayList<>();
        String sql = "SELECT m.codigo, m.nome, m.valor_mensal FROM modalidade m "
                + "JOIN instrutor_modalidade im ON im.codigo_modalidade = m.codigo "
                + "WHERE im.codigo_instrutor = ? ORDER BY m.nome";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, codigoInstrutor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Modalidade(rs.getInt("codigo"), rs.getString("nome"), rs.getDouble("valor_mensal")));
                }
            }
        }
        return lista;
    }

    private void salvarModalidades(Connection c, int codigoInstrutor, List<Modalidade> lista) throws SQLException {
        String sql = "INSERT INTO instrutor_modalidade (codigo_instrutor, codigo_modalidade) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Modalidade m : lista) {
                ps.setInt(1, codigoInstrutor);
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
