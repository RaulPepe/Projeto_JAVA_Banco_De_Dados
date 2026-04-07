package poov;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import poov.dao.DoacaoDAO;
import poov.dao.DoadorDAO;

public class DAOFactory {
    private Connection conexao = null;

    // AJUSTE AQUI: coloque o nome do seu banco, seu usuário e sua senha do Postgres
    private final String url = "jdbc:postgresql://localhost:5432/nome_do_seu_banco";
    private final String usuario = "postgres";
    private final String senha = "sua_senha";

    // Método para abrir a conexão com o banco de dados
    public void abrirConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) {
            // Garante que o driver está carregado (opcional em versões novas do Java)
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver JDBC do PostgreSQL não encontrado na pasta lib!", e);
            }
            
            conexao = DriverManager.getConnection(url, usuario, senha);
            // Desativar o autoCommit é uma boa prática para gerenciar transações manualmente se precisar
            conexao.setAutoCommit(true); 
        }
    }

    // Método para fechar a conexão e liberar recursos
    public void fecharConexao() {
        if (conexao != null) {
            try {
                if (!conexao.isClosed()) {
                    conexao.close();
                }
            } catch (SQLException e) {
                System.err.println("Erro ao fechar a conexão: " + e.getMessage());
            }
        }
    }

    // Entrega o DAO de Doador já com a conexão aberta
    public DoadorDAO criarDoadorDAO() {
        if (conexao == null) {
            throw new IllegalStateException("A conexão precisa estar aberta antes de criar o DAO!");
        }
        return new DoadorDAO(conexao);
    }

    // Entrega o DAO de Doação já com a conexão aberta
    public DoacaoDAO criarDoacaoDAO() {
        if (conexao == null) {
            throw new IllegalStateException("A conexão precisa estar aberta antes de criar o DAO!");
        }
        return new DoacaoDAO(conexao);
    }

    // Método utilitário para centralizar mensagens de erro de SQL
    public static void mostrarSQLException(SQLException e) {
        System.err.println("--- ERRO DE BANCO DE DADOS ---");
        System.err.println("Mensagem: " + e.getMessage());
        System.err.println("Código do Erro: " + e.getErrorCode());
        System.err.println("SQL State: " + e.getSQLState());
    }
}
