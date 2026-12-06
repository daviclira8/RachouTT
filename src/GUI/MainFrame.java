package GUI;

import GUI.telas.JogadoresPanel;
import GUI.telas.JogadorDetalhePanel;
import GUI.telas.FaseDeGruposPanel;
import GUI.telas.MataMataPanel;
import GUI.telas.MenuPrincipalPanel;
import GUI.telas.PartidaPanel;
import GUI.telas.RankPanel;
import GUI.telas.RachaDetalhePanel;
import GUI.telas.RachasPanel;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import fases.Partida;
import racha.GerenciadorRachas;
import racha.Racha;
import persistencia.EstadoAplicacao;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.CardLayout;

public class MainFrame extends JFrame { //Janela Principal do programa
    private static final long serialVersionUID = 1L;

    private static final String INICIO = "inicio";
    private static final String JOGADORES = "jogadores";
    private static final String DETALHE_JOGADOR = "detalheJogador";
    private static final String RACHAS = "rachas";
    private static final String DETALHE_RACHA = "detalheRacha";
    private static final String FASE_GRUPOS = "faseGrupos";
    private static final String MATA_MATA = "mataMata";
    private static final String PARTIDA = "partida";
    private static final String RANK = "rank";

    private final CardLayout layoutTelas;
    private final JPanel telas;
    private final JogadoresCadastrados jogadores;
    private final GerenciadorRachas gerenciadorRachas;
    private FaseDeGruposPanel faseDeGruposPanel;
    private MataMataPanel mataMataPanel;
    private RachaDetalhePanel rachaDetalhePanel;
    private JogadoresPanel jogadoresPanel;
    private JogadorDetalhePanel jogadorDetalhePanel;
    private RankPanel rankPanel;

    public MainFrame(EstadoAplicacao estado) {
        super("RachouTT");

        layoutTelas = new CardLayout();
        telas = new JPanel(layoutTelas);
        jogadores = estado.getJogadores();
        gerenciadorRachas = estado.getGerenciadorRachas();
        rankPanel = new RankPanel(
                () -> mostrarTela(INICIO),
                jogadores,
                jogador -> abrirDetalheJogador(jogador, this::voltarParaRanking)
        );

        MenuPrincipalPanel menuPrincipal = new MenuPrincipalPanel(
                () -> mostrarTela(JOGADORES),
                () -> mostrarTela(RACHAS),
                this::abrirRanking
        );

        telas.add(menuPrincipal, INICIO);
        jogadorDetalhePanel = new JogadorDetalhePanel(this::voltarParaJogadores);
        jogadoresPanel = new JogadoresPanel(
                () -> mostrarTela(INICIO),
                jogadores,
                this::abrirDetalheJogador
        );
        telas.add(jogadoresPanel, JOGADORES);
        telas.add(jogadorDetalhePanel, DETALHE_JOGADOR);
        PartidaPanel partidaPanel = new PartidaPanel(this::voltarParaFaseDeGrupos);
        faseDeGruposPanel = new FaseDeGruposPanel(
                this::voltarParaDetalheRacha,
                (partida, nomeGrupo) -> abrirPartida(
                        partida, nomeGrupo, partidaPanel, this::voltarParaFaseDeGrupos,
                        () -> faseDeGruposPanel.atualizar())
        );
        mataMataPanel = new MataMataPanel(
                this::voltarParaDetalheRacha,
                (partida, nomeEtapa) -> abrirPartida(
                        partida, nomeEtapa, partidaPanel, this::voltarParaMataMata,
                        () -> mataMataPanel.atualizar())
        );
        rachaDetalhePanel = new RachaDetalhePanel(
                () -> mostrarTela(RACHAS),
                racha -> abrirFaseDeGrupos(racha, faseDeGruposPanel),
                racha -> abrirMataMata(racha, mataMataPanel),
                jogadores
        );
        telas.add(new RachasPanel(
                () -> mostrarTela(INICIO),
                gerenciadorRachas,
                racha -> abrirDetalheRacha(racha, rachaDetalhePanel)
        ), RACHAS);
        telas.add(rachaDetalhePanel, DETALHE_RACHA);
        telas.add(faseDeGruposPanel, FASE_GRUPOS);
        telas.add(mataMataPanel, MATA_MATA);
        telas.add(partidaPanel, PARTIDA);
        telas.add(rankPanel, RANK);

        setContentPane(telas);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 520));
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void mostrarTela(String nome) {
        layoutTelas.show(telas, nome);
    }

    private void abrirRanking() {
        rankPanel.atualizarRankings();
        mostrarTela(RANK);
    }

    private void abrirDetalheRacha(Racha racha, RachaDetalhePanel detalheRacha) {
        detalheRacha.mostrarRacha(racha);
        mostrarTela(DETALHE_RACHA);
    }

    private void abrirDetalheJogador(Jogador jogador) {
        abrirDetalheJogador(jogador, this::voltarParaJogadores);
    }

    private void abrirDetalheJogador(Jogador jogador, java.util.function.Consumer<Jogador> voltar) {
        jogadorDetalhePanel.mostrarJogador(jogador, voltar);
        mostrarTela(DETALHE_JOGADOR);
    }

    private void voltarParaJogadores(Jogador jogador) {
        jogadoresPanel.atualizarJogador(jogador);
        mostrarTela(JOGADORES);
    }

    private void voltarParaRanking(Jogador jogador) {
        rankPanel.atualizarRankings();
        mostrarTela(RANK);
    }

    private void abrirFaseDeGrupos(Racha racha, FaseDeGruposPanel faseDeGrupos) {
        faseDeGrupos.mostrarRacha(racha);
        mostrarTela(FASE_GRUPOS);
    }

    private void abrirPartida(Partida partida, String nomeEtapa, PartidaPanel painel,
                              Runnable voltar, Runnable atualizarFase) {
        painel.mostrarPartida(partida, nomeEtapa, voltar, atualizarFase);
        mostrarTela(PARTIDA);
    }

    private void abrirMataMata(Racha racha, MataMataPanel painel) {
        painel.mostrarRacha(racha);
        mostrarTela(MATA_MATA);
    }

    private void voltarParaDetalheRacha() {
        rachaDetalhePanel.atualizar();
        mostrarTela(DETALHE_RACHA);
    }

    private void voltarParaFaseDeGrupos() {
        faseDeGruposPanel.atualizar();
        mostrarTela(FASE_GRUPOS);
    }

    private void voltarParaMataMata() {
        mataMataPanel.atualizar();
        mostrarTela(MATA_MATA);
    }
}
