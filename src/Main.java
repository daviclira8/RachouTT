import CLI.Menus;
import GUI.MainFrame;
import fases.Partida;
import persistencia.EstadoAplicacao;
import persistencia.PersistenciaEstado;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final Path ARQUIVO_ESTADO = Path.of("rachoutt.ser");

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                int opcao = selecionarInterface(scanner);

                if (opcao == 0) {
                    System.out.println("Programa encerrado.");
                    return;
                }

                if (opcao == 3) {
                    if (!confirmarReset(scanner)) {
                        System.out.println("Reset cancelado.\n");
                        continue;
                    }

                    try {
                        PersistenciaEstado.resetar(ARQUIVO_ESTADO);
                        Partida.reiniciarContadorID();
                        System.out.println("Dados apagados. Escolha uma interface para continuar.\n");
                    } catch (IOException e) {
                        System.err.println("Não foi possível apagar os dados: " + e.getMessage());
                    }
                    continue;
                }

                EstadoAplicacao estado;
                try {
                    estado = PersistenciaEstado.carregar(ARQUIVO_ESTADO);
                } catch (IOException | ClassNotFoundException e) {
                    System.err.println("Não foi possível carregar os dados: " + e.getMessage());
                    return;
                }

                registrarSalvamentoNoEncerramento(estado);
                if (opcao == 1) {
                    SwingUtilities.invokeLater(() -> {
                        MainFrame janela = new MainFrame(estado);
                        janela.setVisible(true);
                    });
                } else {
                    iniciarCLI(scanner, estado);
                }
                return;
            }
        }
    }

    private static int selecionarInterface(Scanner scanner) {
        while (true) {
            System.out.println("===== Racha do TT =====");
            System.out.println("1 - Interface gráfica");
            System.out.println("2 - Terminal (CLI)");
            System.out.println("3 - Resetar dados salvos");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            if (!scanner.hasNextLine()) {
                return 0;
            }

            String opcao = scanner.nextLine().trim();
            if (opcao.equals("0") || opcao.equals("1") || opcao.equals("2") || opcao.equals("3")) {
                return Integer.parseInt(opcao);
            }

            System.out.println("Opção inválida. Digite 0, 1, 2 ou 3.\n");
        }
    }

    private static boolean confirmarReset(Scanner scanner) {
        while (true) {
            System.out.print("Isso apagará todos os jogadores e rachas salvos. Confirma? (s/n): ");
            if (!scanner.hasNextLine()) {
                return false;
            }

            String resposta = scanner.nextLine().trim();
            if (resposta.equalsIgnoreCase("s")) {
                return true;
            }
            if (resposta.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Resposta inválida. Digite s ou n.");
        }
    }

    private static void iniciarCLI(Scanner scanner, EstadoAplicacao estado) {
        Menus.menuPrincipal(scanner, estado.getJogadores(), estado.getGerenciadorRachas());
    }

    private static void registrarSalvamentoNoEncerramento(EstadoAplicacao estado) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                PersistenciaEstado.salvar(estado, ARQUIVO_ESTADO);
                System.out.println("Dados salvos em " + ARQUIVO_ESTADO.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Não foi possível salvar os dados: " + e.getMessage());
                e.printStackTrace(System.err);
            }
        }, "salvar-estado"));
    }
}
