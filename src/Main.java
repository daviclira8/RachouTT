import CLI.Menus;
import GUI.MainFrame;
import jogador.JogadoresCadastrados;
import racha.GerenciadorRachas;

import javax.swing.SwingUtilities;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int opcao = selecionarInterface(scanner);

            switch (opcao) {
                case 1:
                    SwingUtilities.invokeLater(() -> {
                        MainFrame janela = new MainFrame();
                        janela.setVisible(true);
                    });
                    break;
                case 2:
                    iniciarCLI(scanner);
                    break;
                default:
                    System.out.println("Programa encerrado.");
            }
        }
    }

    private static int selecionarInterface(Scanner scanner) {
        while (true) {
            System.out.println("===== Racha do TT =====");
            System.out.println("1 - Interface gráfica");
            System.out.println("2 - Terminal (CLI)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            if (!scanner.hasNextLine()) {
                return 0;
            }

            String opcao = scanner.nextLine().trim();
            if (opcao.equals("0") || opcao.equals("1") || opcao.equals("2")) {
                return Integer.parseInt(opcao);
            }

            System.out.println("Opção inválida. Digite 0, 1 ou 2.\n");
        }
    }

    private static void iniciarCLI(Scanner scanner) {
        JogadoresCadastrados jogadores = new JogadoresCadastrados();
        GerenciadorRachas gerenciadorRachas = new GerenciadorRachas(jogadores);
        Menus.menuPrincipal(scanner, jogadores, gerenciadorRachas);
    }
}
