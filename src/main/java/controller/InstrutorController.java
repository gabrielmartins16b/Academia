package controller;

import dao.InstrutorDAO;
import model.Instrutor;
import model.Modalidade;

import java.sql.SQLException;
import java.util.List;

/** Controller de Instrutor: regras de validação + chamadas ao DAO. */
public class InstrutorController {
    private final InstrutorDAO dao = new InstrutorDAO();

    public List<Instrutor> listar() throws SQLException {
        return dao.listar();
    }

    /** Se "existente" for null, cadastra um novo instrutor; senão, atualiza o existente. */
    public void salvar(Instrutor existente, String nome, String especializacao,
                       List<Modalidade> modalidades) throws SQLException {
        nome = (nome == null) ? "" : nome.trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do instrutor.");
        }

        Instrutor i = (existente == null) ? new Instrutor() : existente;
        i.setNome(nome);
        i.setEspecializacao(especializacao == null ? "" : especializacao.trim());
        i.setModalidades(modalidades);

        if (existente == null) dao.inserir(i);
        else dao.atualizar(i);
    }

    public void excluir(Instrutor i) throws SQLException {
        if (i == null) {
            throw new IllegalArgumentException("Selecione um instrutor na tabela.");
        }
        dao.excluir(i.getCodigo());
    }
}
