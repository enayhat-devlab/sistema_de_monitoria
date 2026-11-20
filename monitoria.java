import java.util.Scanner;

public class MONITORIA{

    // Limites do sistema
    static final int MAX_MONITORES = 20;      // quantidade máxima de monitores
    static final int MAX_MATERIAS = 5;        // matérias por monitor
    static final int MAX_HORARIOS = 10;       // horários por monitor
    static final int MAX_SOLICITACOES = 50;   // solicitações de alunos

    static final String[] DIAS = {"Segunda-feira", "Terça-feira", "Quarta-feira",
                                  "Quinta-feira", "Sexta-feira", "Sábado"};
    static final String[] MODALIDADES = {"", "Presencial", "Online", "Ambas"};

    static Scanner entrada = new Scanner(System.in);

    // Dados dos monitores
    static String[] monitorNomes = new String[MAX_MONITORES];                       // vetor: nomes
    static String[][] monitorMaterias = new String[MAX_MONITORES][MAX_MATERIAS];    // matriz: [monitor][matéria]
    static int[] monitorQtdMaterias = new int[MAX_MONITORES];                       // quantas matérias cada um tem
    static String[][] monitorHorarios = new String[MAX_MONITORES][MAX_HORARIOS];    // matriz: [monitor][horário]
    static int[] monitorQtdHorarios = new int[MAX_MONITORES];                       // quantos horários cada um tem
    static int[] monitorModalidade = new int[MAX_MONITORES];                        // 1, 2 ou 3
    static int totalMonitores = 0;                                                  // contador de monitores

    // Dados das solicitações dos alunos
    static String[] solAluno = new String[MAX_SOLICITACOES];
    static String[] solMateria = new String[MAX_SOLICITACOES];
    static int[] solMonitor = new int[MAX_SOLICITACOES];       // índice do monitor escolhido
    static String[] solHorario = new String[MAX_SOLICITACOES];
    static int[] solModalidade = new int[MAX_SOLICITACOES];    // 1 = Presencial, 2 = Online
    static int totalSolicitacoes = 0;                          // contador de solicitações

    public static void main(String[] args) {
        int opcao = 0;

        while (opcao != 3) {
            cabecalho("SISTEMA DE MONITORIA");
            System.out.println();
            System.out.println("1 - Sou Monitor");
            System.out.println("2 - Sou Aluno");
            System.out.println("3 - Sair");
            System.out.println();
            opcao = lerOpcao("Escolha uma opção: ", 1, 3);

            switch (opcao) {
                case 1:
                    cadastrarMonitor();
                    break;
                case 2:
                    cadastrarAluno();
                    break;
                case 3:
                    mostrarRelatorioFinal();
                    System.out.println("\nEncerrando o sistema. Até logo!");
                    break;
            }
        }
    }

    static void cabecalho(String titulo) {
        System.out.println("\n====================================");
        System.out.println("       " + titulo);
        System.out.println("====================================");
    }

    static boolean ehNumero(String texto) {
        if (texto.length() == 0 || texto.length() > 9) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    static int lerOpcao(String mensagem, int min, int max) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            if (ehNumero(texto)) {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            }
            System.out.println("Opção inválida! Digite um número entre " + min + " e " + max + ".");
        }
    }

    static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            if (texto.length() > 0) {
                return texto;
            }
            System.out.println("Este campo não pode ficar vazio!");
        }
    }

    static String lerHora() {
        while (true) {
            String hora = lerTexto("Horário (formato HH:MM, ex.: 14:00): ");
            if (horaValida(hora)) {
                return hora;
            }
            System.out.println("Horário inválido! Use o formato HH:MM entre 00:00 e 23:59.");
        }
    }

    static boolean horaValida(String hora) {
        if (hora.length() != 5 || hora.charAt(2) != ':') {
            return false;
        }
        String hh = hora.substring(0, 2);
        String mm = hora.substring(3, 5);
        if (!ehNumero(hh) || !ehNumero(mm)) {
            return false;
        }
        return Integer.parseInt(hh) <= 23 && Integer.parseInt(mm) <= 59;
    }

    static boolean jaExiste(String[] vetor, int qtd, String valor) {
        for (int i = 0; i < qtd; i++) {
            if (vetor[i].equalsIgnoreCase(valor)) {
                return true;
            }
        }
        return false;
    }

    // Cadastro e edição de monitores
    static void cadastrarMonitor() {
        if (totalMonitores >= MAX_MONITORES) {
            System.out.println("\nLimite de monitores atingido! Não é possível cadastrar mais.");
            return;
        }

        cabecalho("CADASTRO DE MONITOR");

        // Dados temporários: só vão para as estruturas principais após confirmar
        String[] materias = new String[MAX_MATERIAS];
        String[] horarios = new String[MAX_HORARIOS];

        String nome = lerTexto("Nome do monitor: ");
        int qtdMaterias = cadastrarMaterias(materias);
        int qtdHorarios = cadastrarHorarios(horarios);
        int modalidade = lerModalidadeMonitor();

        while (true) {
            mostrarResumoMonitor(nome, materias, qtdMaterias, horarios, qtdHorarios, modalidade);
            int opcao = lerOpcao("Escolha uma opção: ", 1, 3);

            if (opcao == 1) {
                // CONFIRMAR: copia os dados temporários para os vetores/matrizes do sistema
                int pos = totalMonitores;
                monitorNomes[pos] = nome;
                for (int i = 0; i < qtdMaterias; i++) {
                    monitorMaterias[pos][i] = materias[i];
                }
                monitorQtdMaterias[pos] = qtdMaterias;
                for (int i = 0; i < qtdHorarios; i++) {
                    monitorHorarios[pos][i] = horarios[i];
                }
                monitorQtdHorarios[pos] = qtdHorarios;
                monitorModalidade[pos] = modalidade;
                totalMonitores++;   // contador

                System.out.println("\n>>> Cadastro realizado com sucesso! Obrigado, " + nome + "!");
                return;
            } else if (opcao == 2) {
                // EDITAR: escolhe só o campo que deseja mudar
                System.out.println("\nO que deseja editar?");
                System.out.println("1 - Nome");
                System.out.println("2 - Matérias");
                System.out.println("3 - Horários");
                System.out.println("4 - Modalidade");
                System.out.println("5 - Voltar ao resumo");
                int campo = lerOpcao("Escolha uma opção: ", 1, 5);

                switch (campo) {
                    case 1:
                        nome = lerTexto("Novo nome: ");
                        break;
                    case 2:
                        qtdMaterias = cadastrarMaterias(materias);
                        break;
                    case 3:
                        qtdHorarios = cadastrarHorarios(horarios);
                        break;
                    case 4:
                        modalidade = lerModalidadeMonitor();
                        break;
                    case 5:
                        break;
                }
                if (campo != 5) {
                    System.out.println(">>> Informação atualizada!");
                }
            } else {
                System.out.println("\n>>> Cadastro cancelado. Nenhum dado foi salvo.");
                return;
            }
        }
    }

    static int cadastrarMaterias(String[] destino) {
        int qtd = 0;
        System.out.println("\n--- Matérias que deseja ministrar ---");
        while (true) {
            String materia = lerTexto("Nome da matéria: ");

            if (jaExiste(destino, qtd, materia)) {
                System.out.println("Essa matéria já foi cadastrada!");
            } else {
                destino[qtd] = materia;
                qtd++;
                System.out.println(">>> Matéria adicionada!");
            }

            if (qtd == MAX_MATERIAS) {
                System.out.println("Limite de " + MAX_MATERIAS + " matérias atingido.");
                break;
            }
            int mais = lerOpcao("Deseja cadastrar outra matéria? (1 - Sim, 2 - Não): ", 1, 2);
            if (mais == 2) {
                break;
            }
        }
        return qtd;
    }

    static int cadastrarHorarios(String[] destino) {
        int qtd = 0;
        System.out.println("\n--- Horários disponíveis ---");
        while (true) {
            System.out.println("\nDia da semana:");
            for (int i = 0; i < DIAS.length; i++) {
                System.out.println((i + 1) + " - " + DIAS[i]);
            }
            int dia = lerOpcao("Escolha o dia: ", 1, DIAS.length);
            String hora = lerHora();
            String horario = DIAS[dia - 1] + ", " + hora;

            if (jaExiste(destino, qtd, horario)) {
                System.out.println("Esse horário já foi cadastrado!");
            } else {
                destino[qtd] = horario;
                qtd++;
                System.out.println(">>> Horário adicionado!");
            }

            if (qtd == MAX_HORARIOS) {
                System.out.println("Limite de " + MAX_HORARIOS + " horários atingido.");
                break;
            }
            int mais = lerOpcao("Deseja cadastrar outro horário? (1 - Sim, 2 - Não): ", 1, 2);
            if (mais == 2) {
                break;
            }
        }
        return qtd;
    }

    static int lerModalidadeMonitor() {
        System.out.println("\nModalidade das aulas:");
        System.out.println("1 - Presencial");
        System.out.println("2 - Online");
        System.out.println("3 - Ambas");
        return lerOpcao("Escolha uma opção: ", 1, 3);
    }

    static void mostrarResumoMonitor(String nome, String[] materias, int qtdMaterias,
                                     String[] horarios, int qtdHorarios, int modalidade) {
        cabecalho("RESUMO DO CADASTRO");
        System.out.println();
        System.out.println("Nome: " + nome);
        System.out.println("Matérias:");
        for (int i = 0; i < qtdMaterias; i++) {
            System.out.println((i + 1) + " - " + materias[i]);
        }
        System.out.println("Horários disponíveis:");
        for (int i = 0; i < qtdHorarios; i++) {
            System.out.println((i + 1) + " - " + horarios[i]);
        }
        System.out.println();
        System.out.println("Modalidade: " + MODALIDADES[modalidade]);
        System.out.println();
        System.out.println("====================================");
        System.out.println("1 - Confirmar cadastro");
        System.out.println("2 - Editar informações");
        System.out.println("3 - Cancelar");
        System.out.println("====================================");
    }

    // Solicitação de monitoria pelo aluno
    static void cadastrarAluno() {
        if (totalSolicitacoes >= MAX_SOLICITACOES) {
            System.out.println("\nLimite de solicitações atingido! Não é possível registrar mais.");
            return;
        }
        if (totalMonitores == 0) {
            System.out.println("\nAinda não há monitores cadastrados no sistema.");
            System.out.println("Peça para um monitor se cadastrar primeiro.");
            return;
        }

        cabecalho("SOLICITAÇÃO DE MONITORIA");

        String aluno = lerTexto("Nome do aluno: ");

        // 1) matéria (só segue se existir pelo menos um monitor para ela)
        String materia = escolherMateria();
        if (materia == null) {
            System.out.println("\n>>> Solicitação cancelada.");
            return;
        }
        // 2) monitor, 3) horário, 4) modalidade
        int monitor = escolherMonitor(materia);
        int horario = escolherHorario(monitor);
        int modalidade = escolherModalidade(monitor);

        while (true) {
            mostrarResumoAluno(aluno, materia, monitor, horario, modalidade);
            int opcao = lerOpcao("Escolha uma opção: ", 1, 3);

            if (opcao == 1) {
                // CONFIRMAR: grava nos vetores paralelos de solicitações
                int pos = totalSolicitacoes;
                solAluno[pos] = aluno;
                solMateria[pos] = materia;
                solMonitor[pos] = monitor;
                solHorario[pos] = monitorHorarios[monitor][horario];
                solModalidade[pos] = modalidade;
                totalSolicitacoes++;   // contador

                System.out.println("\n>>> Monitoria solicitada com sucesso! Bons estudos, " + aluno + "!");
                return;
            } else if (opcao == 2) {
                System.out.println("\nO que deseja editar?");
                System.out.println("1 - Matéria");
                System.out.println("2 - Monitor");
                System.out.println("3 - Horário");
                System.out.println("4 - Modalidade");
                System.out.println("5 - Voltar ao resumo");
                int campo = lerOpcao("Escolha uma opção: ", 1, 5);

                switch (campo) {
                    case 1:
                        // Mudou a matéria -> nova busca de monitores e refaz o resto
                        String nova = escolherMateria();
                        if (nova != null) {
                            materia = nova;
                            monitor = escolherMonitor(materia);
                            horario = escolherHorario(monitor);
                            modalidade = escolherModalidade(monitor);
                            System.out.println(">>> Matéria atualizada!");
                        }
                        break;
                    case 2:
                        // Mudou o monitor -> horário e modalidade dependem dele
                        monitor = escolherMonitor(materia);
                        horario = escolherHorario(monitor);
                        modalidade = escolherModalidade(monitor);
                        System.out.println(">>> Monitor atualizado!");
                        break;
                    case 3:
                        horario = escolherHorario(monitor);
                        System.out.println(">>> Horário atualizado!");
                        break;
                    case 4:
                        modalidade = escolherModalidade(monitor);
                        System.out.println(">>> Modalidade atualizada!");
                        break;
                    case 5:
                        break;
                }
            } else {
                System.out.println("\n>>> Solicitação cancelada. Nada foi registrado.");
                return;
            }
        }
    }

    static String escolherMateria() {
        int[] encontrados = new int[MAX_MONITORES];
        while (true) {
            String materia = lerTexto("Matéria que deseja estudar: ");
            int qtd = buscarMonitores(materia, encontrados);

            if (qtd > 0) {
                return materia;
            }
            System.out.println("\nNão há monitores disponíveis para \"" + materia + "\".");
            int opcao = lerOpcao("1 - Tentar outra matéria, 2 - Voltar: ", 1, 2);
            if (opcao == 2) {
                return null;
            }
        }
    }

    static int buscarMonitores(String materia, int[] encontrados) {
        int qtd = 0;
        for (int m = 0; m < totalMonitores; m++) {
            if (monitorTemMateria(m, materia)) {
                encontrados[qtd] = m;
                qtd++;
            }
        }
        return qtd;
    }

    static boolean monitorTemMateria(int m, String materia) {
        for (int j = 0; j < monitorQtdMaterias[m]; j++) {
            if (monitorMaterias[m][j].equalsIgnoreCase(materia)) {
                return true;
            }
        }
        return false;
    }

    static int escolherMonitor(String materia) {
        int[] encontrados = new int[MAX_MONITORES];
        int qtd = buscarMonitores(materia, encontrados);

        cabecalho("MONITORES DISPONÍVEIS");
        System.out.println("\nMatéria: " + materia + "\n");

        for (int i = 0; i < qtd; i++) {
            int m = encontrados[i];
            System.out.println((i + 1) + " - " + monitorNomes[m]);
            System.out.println("    Horários: " + horariosEmTexto(m));
            System.out.println("    Modalidade: " + MODALIDADES[monitorModalidade[m]]);
        }
        System.out.println();
        int escolha = lerOpcao("Escolha o monitor desejado: ", 1, qtd);
        return encontrados[escolha - 1];   // converte posição da lista -> índice do monitor
    }

    static String horariosEmTexto(int m) {
        String texto = "";
        for (int j = 0; j < monitorQtdHorarios[m]; j++) {
            if (j > 0) {
                texto = texto + " | ";
            }
            texto = texto + monitorHorarios[m][j];
        }
        return texto;
    }

    static int escolherHorario(int m) {
        System.out.println("\nHorários de " + monitorNomes[m] + ":");
        for (int j = 0; j < monitorQtdHorarios[m]; j++) {
            System.out.println((j + 1) + " - " + monitorHorarios[m][j]);
        }
        int escolha = lerOpcao("Escolha o horário: ", 1, monitorQtdHorarios[m]);
        return escolha - 1;
    }

    static int escolherModalidade(int m) {
        int oferecida = monitorModalidade[m];

        if (oferecida == 1 || oferecida == 2) {
            // Só existe uma opção: seleciona automaticamente
            System.out.println("\n" + monitorNomes[m] + " atende apenas na modalidade "
                    + MODALIDADES[oferecida] + ". Modalidade selecionada automaticamente.");
            return oferecida;
        }
        System.out.println("\nModalidade da aula:");
        System.out.println("1 - Presencial");
        System.out.println("2 - Online");
        return lerOpcao("Escolha a modalidade: ", 1, 2);
    }

    static void mostrarResumoAluno(String aluno, String materia, int monitor,
                                   int horario, int modalidade) {
        cabecalho("RESUMO DA MONITORIA");
        System.out.println();
        System.out.println("Aluno: " + aluno);
        System.out.println("Matéria: " + materia);
        System.out.println("Monitor: " + monitorNomes[monitor]);
        System.out.println("Horário: " + monitorHorarios[monitor][horario]);
        System.out.println("Modalidade: " + MODALIDADES[modalidade]);
        System.out.println();
        System.out.println("====================================");
        System.out.println("1 - Confirmar monitoria");
        System.out.println("2 - Editar informações");
        System.out.println("3 - Cancelar solicitação");
        System.out.println("====================================");
    }

    // Relatório exibido ao encerrar o programa
    static void mostrarRelatorioFinal() {
        cabecalho("RELATÓRIO DA SESSÃO");
        System.out.println("\nMonitores cadastrados: " + totalMonitores);
        for (int i = 0; i < totalMonitores; i++) {
            System.out.println("- " + monitorNomes[i]);
        }
        System.out.println("\nMonitorias solicitadas: " + totalSolicitacoes);
        for (int i = 0; i < totalSolicitacoes; i++) {
            System.out.println("- " + solAluno[i] + " | " + solMateria[i] + " | Monitor: "
                    + monitorNomes[solMonitor[i]] + " | " + solHorario[i] + " | "
                    + MODALIDADES[solModalidade[i]]);
        }
    }
}
