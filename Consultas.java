import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class Consultas {

    // Metodo auxiliar para listar as opções de IDs disponíveis antes das consultas
    public void exibirAcoesDisponiveis() {
        // TRY-WITH-RESOURCES:
        // Em vez de abrir a conexão e fechar manualmente no finally,
        // declaramos os recursos (Connection, Statement, ResultSet) dentro do try().
        // Quando o bloco try termina (com sucesso ou erro), esses recursos são
        // fechados AUTOMATICAMENTE pelo Java, evitando vazamento de memória.
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT idAcao_Extensao, titulo, modalidade " +
                             "FROM Acao")) {

            System.out.println("\n --- Ações Cadastradas no Banco ---");
            // rs.next(): avança para próxima linha do resultado
            // Retorna true se existir próxima linha, false se acabar
            // O while fica repetindo enquanto houver linhas para ler
            while (rs.next()) {
                // rs.getInt("idAcao_Extensao"): lê o valor da coluna idAcao_Extensao como número inteiro
                // rs.getString("modalidade"): lê o valor da coluna modalidade como texto
                // rs.getString("titulo"): lê o valor da coluna titulo como texto
                System.out.println("ID: " + rs.getInt("idAcao_Extensao") + " | [" +
                        rs.getString("modalidade") + "] " + rs.getString("titulo"));
            }
            System.out.println("-------------------------------------------");
        } catch (SQLException e) {
            // Captura erros de conexão ou SQL
            // getMessage(): retorna a mensagem de erro detalhada
            System.err.println("Erro ao listar ações disponíveis: " + e.getMessage());
        }
    }

    // 1. Quais alunos participam ou participaram de determinado projeto de extensão
    public void listarAlunosPorAcao(int idAcao) {
        // TRY-WITH-RESOURCES: Connection, Statement e ResultSet são declarados aqui
        // e fechados automaticamente ao final do bloco
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT u.nome, d.matricula, pd.funcao_aluno " +
                             "FROM Participacao_Discente pd " +
                             "JOIN Discente d ON pd.idDiscente = d.idDiscente " +
                             "JOIN Usuario u ON d.idDiscente = u.idUsuario " +
                             "WHERE pd.idAcao_Extensao = " + idAcao)) {

            System.out.println("\n[Consulta 1] Alunos na Acao ID: " + idAcao);
            // Percorre cada aluno retornado na consulta
            while (rs.next()) {
                // Imprime matrícula, nome e função de cada aluno
                System.out.println("Matricula: " + rs.getString("matricula") +
                        " | Nome: " + rs.getString("nome") +
                        " | Função: " + rs.getString("funcao_aluno"));
            }
        } catch (SQLException e) {
            // Imprime erro se acontecer
            System.err.println("Erro na Consulta 1: " + e.getMessage());
        }
    }

    // 2. Quantas horas de extensão (carga horária semanal acumulada) cada discente possui
    public void exibirCargaHorariaPorDiscente() {
        // TRY-WITH-RESOURCES: os 3 recursos são abertos e fechados automaticamente
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT u.nome, d.matricula, SUM(pd.ch_semanal) as total_horas " +
                             "FROM Participacao_Discente pd " +
                             "JOIN Discente d ON pd.idDiscente = d.idDiscente " +
                             "JOIN Usuario u ON d.idDiscente = u.idUsuario " +
                             "GROUP BY d.idDiscente, u.nome, d.matricula")) {

            System.out.println("\n[Consulta 2] Carga Horária Semanal Total por Discente ");
            while (rs.next()) {
                // rs.getInt("total_horas"): lê o resultado da função SUM()
                // "total_horas" é o apelido (alias) que demos na SQL
                System.out.println("Aluno: " + rs.getString("nome") +
                        " | Total: " + rs.getInt("total_horas") + "h/semana");
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 2: " + e.getMessage());
        }
    }

    // 3. Quais projetos/ações possuem o maior número de participantes cadastrados
    public void listarAcoesMaisPopulares() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT a.idAcao_Extensao, a.titulo, COUNT(pd.idDiscente) as qtd_participantes " +
                             "FROM Acao a " +
                             "LEFT JOIN Participacao_Discente pd ON a.idAcao_Extensao = pd.idAcao_Extensao " +
                             "GROUP BY a.idAcao_Extensao, a.titulo " +
                             "ORDER BY qtd_participantes DESC")) {

            System.out.println("\n[Consulta 3] Ranking de Acoes por Número de Participantes");
            while (rs.next()) {
                System.out.println("Acao: " + rs.getString("titulo") +
                        " | Alunos: " + rs.getInt("qtd_participantes"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 3: " + e.getMessage());
        }
    }

    // 4. Quais docentes coordenam mais ações de extensão (Ranking de Coordenadores)
    public void listarDocentesMaisAtivos() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT u.nome, s.siape, COUNT(a.idAcao_Extensao) as total_coordenado " +
                             "FROM Acao a " +
                             "JOIN Servidor_Acao s ON a.idCoordenador = s.idServidor " +
                             "JOIN Usuario u ON s.idServidor = u.idUsuario " +
                             "GROUP BY s.idServidor, u.nome, s.siape " +
                             "ORDER BY total_coordenado DESC")) {

            System.out.println("\n[Consulta 4] Docentes que mais Coordenam Ações ");
            while (rs.next()) {
                System.out.println("Professor: " + rs.getString("nome") +
                        " | SIAPE: " + rs.getString("siape") +
                        " | Coordenadas: " + rs.getInt("total_coordenado"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 4: " + e.getMessage());
        }
    }

    // 5. Quais instituições externas parceiras participam de projetos da faculdade
    public void listarInstituicoesParceiras() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT ip.nome_instituicao, ip.tipo_instituicao, a.titulo " +
                             "FROM Parceria_Acao pa " +
                             "JOIN Instituicao_Parceira ip ON pa.idInstituicao_Parceira = ip.idInstituicao_Parceira " +
                             "JOIN Acao a ON pa.idAcao_Extensao = a.idAcao_Extensao")) {

            System.out.println("\n--- [Consulta 5] Instituicoes Externas Parceiras e seus Projetos ---");
            while (rs.next()) {
                System.out.println("Parceiro: " + rs.getString("nome_instituicao") +
                        " (" + rs.getString("tipo_instituicao") +
                        ") -> Acao: " + rs.getString("titulo"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 5: " + e.getMessage());
        }
    }

    // 6. Quais ações estão com status Ativa ou Encerrada
    public void listarAcoesPorStatus(String status) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT idAcao_Extensao, titulo, modalidade " +
                             "FROM Acao " +
                             "WHERE status_acao = '" + status + "'")) {

            System.out.println("\n[Consulta 6] Acoes com Status: " + status);
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("idAcao_Extensao") +
                        " | Titulo: " + rs.getString("titulo") +
                        " | Modalidade: " + rs.getString("modalidade"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 6: " + e.getMessage());
        }
    }

    // 7. Qual a distribuição quantitativa das atividades por modalidade de extensão
    public void exibirDistribuicaoPorModalidade() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT modalidade, COUNT(*) as total " +
                             "FROM Acao " +
                             "GROUP BY modalidade")) {

            System.out.println("\n[Consulta 7] Distribuição de Atividades por Modalidade ");
            while (rs.next()) {
                System.out.println("Modalidade: " + rs.getString("modalidade") +
                        " | Quantidade: " + rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 7: " + e.getMessage());
        }
    }

    // 8. Relatório Técnico: Quais ações possuem documentos pendentes/cadastrados e suas URLs
    public void listarDocumentosPorAcao() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT a.titulo, d.tipo_documento, d.url_arquivo " +
                             "FROM Documento_Acao d " +
                             "JOIN Acao a ON d.idAcao = a.idAcao_Extensao")) {

            System.out.println("\n[Consulta 8] Repositório de Documentação do Sistema ");
            while (rs.next()) {
                System.out.println("Acao: " + rs.getString("titulo") +
                        " | Tipo Doc: " + rs.getString("tipo_documento") +
                        " | Link: " + rs.getString("url_arquivo"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 8: " + e.getMessage());
        }
    }

    // 9. Quais Cursos possuem mais alunos engajados em atividades de extensão
    public void listarEngajamentoPorCurso() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT c.nomeCurso, COUNT(DISTINCT pd.idDiscente) as total_alunos " +
                             "FROM Participacao_Discente pd " +
                             "JOIN Discente d ON pd.idDiscente = d.idDiscente " +
                             "JOIN Curso c ON d.idCurso = c.idCurso " +
                             "GROUP BY c.idCurso, c.nomeCurso ORDER BY total_alunos DESC")) {

            System.out.println("\n[Consulta 9] Alunos Engajados em Extensao por Curso ---");
            while (rs.next()) {
                System.out.println("Curso: " + rs.getString("nomeCurso") +
                        " | Alunos Distintos: " + rs.getInt("total_alunos"));
            }
        } catch (SQLException e) {
            System.err.println("Erro na C9: " + e.getMessage());
        }
    }

    // 10. Listar Cursos de Extensão específicos que possuem carga horária superior a um limite informado
    public void listarCursosCargaHorariaMinima(int chMinima) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT a.titulo, ca.carga_horaria " +
                             "FROM Curso_Acao ca " +
                             "JOIN Acao a ON ca.idAcao = a.idAcao_Extensao " +
                             "WHERE ca.carga_horaria >= " + chMinima)) {

            System.out.println("\n--- [Consulta 10] Cursos com Carga Horária >= " + chMinima + " h");
            while (rs.next()) {
                System.out.println("Curso de Extensao: " + rs.getString("titulo") +
                        " | Carga Horaria: " + rs.getInt("carga_horaria") + "h");
            }
        } catch (SQLException e) {
            System.err.println("Erro na Consulta 10: " + e.getMessage());
        }
    }
}