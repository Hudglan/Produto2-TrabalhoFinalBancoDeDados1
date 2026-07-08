import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Classe responsável por gerenciar a conexão com o banco de dados MySQL.
// Ela centraliza as configurações de conexão (URL, usuário, senha)
// fornece um metodo para obter uma conexão sempre que necessário.

public class DatabaseConnection {

    // URL de conexão: endereço do banco de dados
    // jdbc:mysql:// = protocolo JDBC para MySQL
    // localhost:3306 = servidor local na porta padrão do MySQL (3306)
    // Extensao_Universitaria = nome do banco de dados criado
    private static final String URL = "jdbc:mysql://localhost:3306/extensao_universitaria";

    // Usuário do banco de dados (padrão do MySQL é root)
    private static final String USER = "root";

    // Senha do usuário root do MySQL
    private static final String PASSWORD = "";

    // Metodo que cria e retorna uma conexão com o banco de dados.
    // Este metodo é chamado sempre que precisamos executar uma consulta SQL.
    //
    // @return Connection - objeto que representa a conexão com o banco
    // @throws SQLException - se houver erro na conexão ou driver não encontrado

    public static Connection getConnection() throws SQLException {
        try {
            // Carrega o driver JDBC do MySQL na memória
            // Class.forName() procura e carrega a classe do driver
            // "com.mysql.cj.jdbc.Driver" é a classe do conector MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Estabelece a conexão com o banco de dados
            // DriverManager.getConnection() usa a URL, usuário e senha
            // para criar uma conexão ativa com o MySQL
            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (ClassNotFoundException e) {
            // Este erro acontece se o driver MySQL não estiver no projeto
            // Lança uma exceção SQL informando que o driver não foi encontrado
            throw new SQLException("Driver MySQL nao encontrado!", e);
        }
    }
}