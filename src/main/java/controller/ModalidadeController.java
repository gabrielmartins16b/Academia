package controller;

import dao.ModalidadeDAO;
import model.Modalidade;

import java.sql.SQLException;
import java.util.List;

/** Controller de Modalidade: regras de validação + chamadas ao DAO. */
public class ModalidadeController {
    private final ModalidadeDAO dao = new ModalidadeDAO();

    public List<Modalidade> listar() throws SQLException {
        return dao.listar();
    }

    /** Se "existente" for null, cadastra uma nova; senão, atualiza a existente. */
    public void salvar(Modalidade existente, String nome, String valorTexto) throws SQLException {
        nome = (nome == null) ? "" : nome.trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome da modalidade.");
        }

        double valor;
        try {
            valor = Double.parseDouble(valorTexto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um valor mensal válido (ex: 90.00).");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor mensal deve ser maior que zero.");
        }

        Modalidade m = (existente == null) ? new Modalidade() : existente;
        m.setNome(nome);
        m.setValorMensal(valor);

        if (existente == null) dao.inserir(m);
        else dao.atualizar(m);
    }

    public void excluir(Modalidade m) throws SQLException {
        if (m == null) {
            throw new IllegalArgumentException("Selecione uma modalidade na tabela.");
        }
        dao.excluir(m.getCodigo());
    }
}
