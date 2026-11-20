import java.util.Scanner;

public class Monitoria {

    static Scanner entrada = new Scanner(System.in);

    // ---------- DADOS DOS MONITORES ----------
    static String[] nomesMonitores = new String[10];      // vetor: nome de cada monitor
    static String[] horarios = new String[10];            // vetor: horário de cada monitor
    static String[][] materias = new String[10][3];       // matriz: [monitor][matéria]
    static int[] qtdMaterias = new int[10];               // quantas matérias cada monitor tem
    static int totalMonitores = 0;                        // quantos monitores já foram cadastrados

    // ---------- DADOS DAS SOLICITAÇÕES ----------
    static String[] nomesAlunos = new String[30];         // vetor: nome do aluno
    static String[] materiasAlunos = new String[30];      // vetor: matéria pedida
    static String[] monitoresAlunos = new String[30];     // vetor: nome do monitor escolhido
    static int totalAlunos = 0;                           // quantas solicitações já foram feitas

    // ---------- PROGRAMA PRINCIPAL ----------
    public static void main(String[] args) {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== SISTEMA DE MONITORIA =====");
            System.out.println("1 - Cadastrar monitor");
            System.out.println("2 - Solicitar monitoria (aluno)");
            System.out.println("3 - Listar monitores");
            System.out.println("4 - Listar solicitações");
            System.out.println("0 - Sair");
            opcao = lerNumero("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    cadastrarMonitor();
                    break;
                case 2:
                    cadastrarAluno();
                    break;
                case 3:
                    listarMonitores();
                    break;
                case 4:
                    listarSolicitacoes();
                    break;
                case 0:
                    System.out.println("Encerrando o sistema. Até logo!");
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    // ---------- FUNÇÃO AUXILIAR: lê um número digitado ----------
    static int lerNumero(String mensagem) {
        System.out.print(mensagem);
        String texto = entrada.nextLine();
        return Integer.parseInt(texto.trim());
    }

    // ---------- 1) CADASTRAR MONITOR ----------
    static void cadastrarMonitor() {
        if (totalMonitores == 10) {
            System.out.println("Limite de monitores atingido!");
            return;
        }

        System.out.println("\n--- Cadastro de Monitor ---");
        System.out.print("Nome do monitor: ");
        nomesMonitores[totalMonitores] = entrada.nextLine();

        System.out.print("Horário disponível (ex.: Segunda 14:00): ");
        horarios[totalMonitores] = entrada.nextLine();

        int qtd = lerNumero("Quantas matérias ele ensina (1 a 3)? ");
        while (qtd < 1 || qtd > 3) {
            System.out.println("Digite um número de 1 a 3.");
            qtd = lerNumero("Quantas matérias ele ensina (1 a 3)? ");
        }
        qtdMaterias[totalMonitores] = qtd;

        for (int i = 0; i < qtd; i++) {
            System.out.print("Matéria " + (i + 1) + ": ");
            materias[totalMonitores][i] = entrada.nextLine();
        }

        totalMonitores++;
        System.out.println("Monitor cadastrado com sucesso!");
    }

    // ---------- 2) SOLICITAR MONITORIA ----------
    static void cadastrarAluno() {
        if (totalMonitores == 0) {
            System.out.println("Ainda não há monitores cadastrados.");
            return;
        }
        if (totalAlunos == 30) {
            System.out.println("Limite de solicitações atingido!");
            return;
        }

        System.out.println("\n--- Solicitação de Monitoria ---");
        System.out.print("Nome do aluno: ");
        String aluno = entrada.nextLine();

        System.out.print("Matéria que deseja estudar: ");
        String materia = entrada.nextLine();

        // mostra os monitores que ensinam essa matéria
        System.out.println("\nMonitores disponíveis para " + materia + ":");
        boolean achou = false;
        for (int i = 0; i < totalMonitores; i++) {
            if (monitorTemMateria(i, materia)) {
                System.out.println((i + 1) + " - " + nomesMonitores[i] + " (" + horarios[i] + ")");
                achou = true;
            }
        }

        if (achou == false) {
            System.out.println("Nenhum monitor encontrado para essa matéria.");
            return;
        }

        // aluno escolhe o monitor pelo número que aparece na lista
        int escolha = lerNumero("Digite o número do monitor escolhido: ");
        while (escolha < 1 || escolha > totalMonitores || !monitorTemMateria(escolha - 1, materia)) {
            System.out.println("Escolha inválida! Digite um número da lista.");
            escolha = lerNumero("Digite o número do monitor escolhido: ");
        }

        nomesAlunos[totalAlunos] = aluno;
        materiasAlunos[totalAlunos] = materia;
        monitoresAlunos[totalAlunos] = nomesMonitores[escolha - 1];
        totalAlunos++;

        System.out.println("Monitoria solicitada com sucesso, " + aluno + "!");
    }

    // ---------- FUNÇÃO: verifica se um monitor ensina uma matéria ----------
    static boolean monitorTemMateria(int monitor, String materia) {
        for (int j = 0; j < qtdMaterias[monitor]; j++) {
            if (materias[monitor][j].equalsIgnoreCase(materia)) {
                return true;
            }
        }
        return false;
    }

    // ---------- 3) LISTAR MONITORES ----------
    static void listarMonitores() {
        System.out.println("\n--- Monitores cadastrados: " + totalMonitores + " ---");
        for (int i = 0; i < totalMonitores; i++) {
            System.out.println("\nNome: " + nomesMonitores[i]);
            System.out.println("Horário: " + horarios[i]);
            System.out.print("Matérias: ");
            for (int j = 0; j < qtdMaterias[i]; j++) {
                System.out.print(materias[i][j] + "  ");
            }
            System.out.println();
        }
    }

    // ---------- 4) LISTAR SOLICITAÇÕES ----------
    static void listarSolicitacoes() {
        System.out.println("\n--- Solicitações: " + totalAlunos + " ---");
        for (int i = 0; i < totalAlunos; i++) {
            System.out.println("Aluno: " + nomesAlunos[i]
                    + " | Matéria: " + materiasAlunos[i]
                    + " | Monitor: " + monitoresAlunos[i]);
        }
    }
}
