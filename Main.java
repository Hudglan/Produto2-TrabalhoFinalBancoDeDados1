import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Consultas consultas = new Consultas();

        // Variável que armazena a opção escolhida pelo usuário no menu
        // Começa com -1 para garantir que o while execute pelo menos uma vez
        int opcao = -1;

        // Loop principal: fica repetindo enquanto o usuário não escolher 0 (sair)
        while (opcao != 0) {
            System.out.println("\n===================================");
            System.out.println("     MENU DE CONSULTAS     ");
            System.out.println("===================================");
            System.out.println("1  - Listar discentes por ID da acao");
            System.out.println("2  - Ver carga horaria semanal acumulada por discente");
            System.out.println("3  - Ranking de acoes com mais participantes");
            System.out.println("4  - Ranking de docentes que coordenam mais acoes");
            System.out.println("5  - Ver instituicoes parceiras vinculadas");
            System.out.println("6  - Listar acoes ativas");
            System.out.println("7  - Listar acoes encerradas");
            System.out.println("8  - Distribuicao quantitativa por modalidade");
            System.out.println("9  - Relatorio de documentos enviados");
            System.out.println("10 - Ranking de engajamento por Curso Academico");
            System.out.println("11 - Filtrar Cursos de Extensao por CH minima");
            System.out.println("0  - Sair do Sistema");
            System.out.print("Escolha uma opcao: ");

            // Tratamento de erro: Try-catch para evitar crash se o usuário digitar letra
            // InputMismatchException acontece quando nextInt() recebe algo que não é número
            try {
                // Lê o número digitado pelo usuário e armazena na variável opcao
                opcao = scanner.nextInt();
            } catch (java.util.InputMismatchException e) {
                // Se o usuário digitou letra ou caractere especial em vez de número
                System.out.println("\nOpcao invalida! Digite apenas numeros.");
                scanner.next();
                continue;       // Volta para o início do while, mostrando o menu novamente
            }

            // Switch: estrutura de decisão que executa código diferente
            // dependendo do valor da variável opcao
            switch (opcao) {
                case 1:
                    // Primeiro mostra quais ações existem no banco
                    consultas.exibirAcoesDisponiveis();
                    // Pede para o usuário digitar o ID da ação que quer consultar
                    System.out.print("Digite o ID da Acao/Projeto: ");

                    // Tratamento de erro: Mesmo tratamento para o ID da ação
                    try {
                        int idAcao = scanner.nextInt();
                        // Executa a consulta 1: lista alunos daquela ação específica
                        consultas.listarAlunosPorAcao(idAcao);
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("\nID invalido! Digite apenas numeros.");
                        scanner.next();
                    }
                    break;

                case 2:
                    // Executa a consulta 2: mostra carga horária de todos os alunos
                    consultas.exibirCargaHorariaPorDiscente();
                    break;

                case 3:
                    // Executa a consulta 3: ranking de ações mais populares
                    consultas.listarAcoesMaisPopulares();
                    break;

                case 4:
                    // Executa a consulta 4: ranking de professores que mais coordenam
                    consultas.listarDocentesMaisAtivos();
                    break;

                case 5:
                    // Executa a consulta 5: lista instituições parceiras
                    consultas.listarInstituicoesParceiras();
                    break;

                case 6:
                    // Executa a consulta 6: lista apenas ações com status "Ativa"
                    consultas.listarAcoesPorStatus("Ativa");
                    break;

                case 7:
                    // Executa a consulta 7: lista apenas ações com status "Encerrada"
                    consultas.listarAcoesPorStatus("Encerrada");
                    break;

                case 8:
                    // Executa a consulta 8: mostra quantas ações existem por modalidade
                    consultas.exibirDistribuicaoPorModalidade();
                    break;

                case 9:
                    // Executa a consulta 9: relatório de documentos enviados
                    consultas.listarDocumentosPorAcao();
                    break;

                case 10:
                    // Executa a consulta 10: ranking de cursos com mais alunos em extensão
                    consultas.listarEngajamentoPorCurso();
                    break;

                case 11:
                    // Pede para o usuário digitar a carga horária mínima
                    System.out.print("Digite a carga horaria minima: ");

                    // Mesmo tratamento de erro para a carga horária
                    try {
                        int chMinima = scanner.nextInt();
                        // Executa a consulta 11: filtra cursos de extensão por CH mínima
                        consultas.listarCursosCargaHorariaMinima(chMinima);
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("\nCarga horaria invalida! Digite apenas numeros.");
                        scanner.next();
                    }
                    break;

                case 0:
                    // Opção de saída: encerra o programa
                    System.out.println("Saindo...");
                    break;

                default:
                    // Caso o usuário digite um número que não existe no menu
                    System.out.println("Opcao invalida!");
            }
        }
    }
}