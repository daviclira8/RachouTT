package GUI;

import GUI.telas.JogadoresPanel;
import GUI.telas.MenuPrincipalPanel;
import GUI.telas.RankPanel;
import GUI.telas.RachasPanel;
import jogador.JogadoresCadastrados;
import racha.GerenciadorRachas;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.CardLayout;

public class MainFrame extends JFrame { //Janela Principal do programa
    private static final long serialVersionUID = 1L;

    private static final String INICIO = "inicio";
    private static final String JOGADORES = "jogadores";
    private static final String RACHAS = "rachas";
    private static final String RANK = "rank";

    private final CardLayout layoutTelas;
    private final JPanel telas;
    private final JogadoresCadastrados jogadores;
    private final GerenciadorRachas gerenciadorRachas;

    public MainFrame() {
        super("RachouTT");

        layoutTelas = new CardLayout();
        telas = new JPanel(layoutTelas);
        jogadores = new JogadoresCadastrados();
        gerenciadorRachas = new GerenciadorRachas(jogadores);

        MenuPrincipalPanel menuPrincipal = new MenuPrincipalPanel(
                () -> mostrarTela(JOGADORES),
                () -> mostrarTela(RACHAS),
                () -> mostrarTela(RANK)
        );

        telas.add(menuPrincipal, INICIO);
        telas.add(new JogadoresPanel(() -> mostrarTela(INICIO), jogadores), JOGADORES);
        telas.add(new RachasPanel(() -> mostrarTela(INICIO), gerenciadorRachas), RACHAS);
        telas.add(new RankPanel(() -> mostrarTela(INICIO)), RANK);

        setContentPane(telas);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 520));
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void mostrarTela(String nome) {
        layoutTelas.show(telas, nome);
    }
}
