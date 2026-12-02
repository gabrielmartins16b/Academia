package controller;

import dao.AlunoDAO;
import model.Aluno;
import model.Modalidade;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Controller de Aluno: regras de validação + chamadas ao DAO. */
public class AlunoController {
    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final AlunoDAO dao = new AlunoDAO();

    public List<Aluno> listar() throws SQLException {
        return dao.listar();
    }

    /** Se "existente" for null, cadastra um novo aluno; senão, atualiza o existente. */
    public void salvar(Aluno existente, String nome, String nascimentoTexto, String telefone,
                       List<Modalidade> modalidades) throws SQLException {
        nome = (nome == null) ? "" : nome.trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do aluno.");
        }

        LocalDate nascimento = null;
        String texto = (nascimentoTexto == null) ? "" : nascimentoTexto.trim();
        if (!texto.isEmpty()) {
            try {
                nascimento = LocalDate.parse(texto, FORMATO);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Data de nascimento inválida. Use dd/mm/aaaa.");
            }
        }

        Aluno a = (existente == null) ? new Aluno() : existente;
        a.setNome(nome);
        a.setDataNascimento(nascimento);
        a.setTelefone(telefone == null ? "" : telefone.trim());
        a.setModalidades(modalidades);

        if (existente == null) dao.inserir(a);
        else dao.atualizar(a);
    }

    public void excluir(Aluno a) throws SQLException {
        if (a == null) {
            throw new IllegalArgumentException("Selecione um aluno na tabela.");
        }
        dao.excluir(a.getMatricula());
    }
}
