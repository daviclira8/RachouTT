package GUI.telas;

import GUI.Dialogos;
import jogador.Jogador;
import jogador.Posicao;
import jogador.estatisticas.EstatisticaJogador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class JogadorDetalhePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private Consumer<Jogador> voltar;
    private final JLabel titulo = new JLabel();
    private final JLabel nome = new JLabel();
    private final JLabel id = new JLabel();
    private final JLabel posicao = new JLabel();
    private final JLabel gols = new JLabel();
    private final JLabel assistencias = new JLabel();
    private final JLabel golsSofridos = new JLabel();
    private final JLabel vitorias = new JLabel();
    private final JLabel titulos = new JLabel();
    private final JLabel partidasJogadas = new JLabel();
    private final JLabel notaGeral = new JLabel();
    private final JTextArea historicoNotas = new JTextArea();
    private Jogador jogador;

    public JogadorDetalhePanel(Consumer<Jogador> voltar) {
        super(new BorderLayout(0, 16));
        this.voltar = voltar;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel cabecalho = new JPanel(new BorderLayout(8, 0));
        cabecalho.setOpaque(false);
        JButton botaoVoltar = new JButton("Voltar aos jogadores");
        botaoVoltar.addActionListener(evento -> {
            if (jogador != null) {
                this.voltar.accept(jogador);
            }
        });
        cabecalho.add(botaoVoltar, BorderLayout.WEST);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        cabecalho.add(titulo, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        JPanel cartao = new JPanel(new BorderLayout(0, 14));
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel subtituloInformacoes = new JLabel("Informações do jogador");
        subtituloInformacoes.setFont(new Font("SansSerif", Font.BOLD, 18));
        cartao.add(subtituloInformacoes, BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 16));
        conteudo.setOpaque(false);
        JPanel dados = new JPanel(new GridLayout(0, 2, 10, 10));
        dados.setOpaque(false);
        adicionarDado(dados, "Nome", nome);
        adicionarDado(dados, "ID", id);
        adicionarDado(dados, "Posição", posicao);
        adicionarDado(dados, "Gols", gols);
        adicionarDado(dados, "Assistências", assistencias);
        adicionarDado(dados, "Gols sofridos", golsSofridos);
        adicionarDado(dados, "Vitórias", vitorias);
        adicionarDado(dados, "Títulos", titulos);
        adicionarDado(dados, "Partidas jogadas", partidasJogadas);
        adicionarDado(dados, "Nota geral", notaGeral);
        conteudo.add(dados, BorderLayout.NORTH);

        JPanel painelHistorico = new JPanel(new BorderLayout(0, 8));
        painelHistorico.setOpaque(false);
        JLabel tituloHistorico = new JLabel("Histórico de notas");
        tituloHistorico.setFont(new Font("SansSerif", Font.BOLD, 15));
        painelHistorico.add(tituloHistorico, BorderLayout.NORTH);
        historicoNotas.setEditable(false);
        historicoNotas.setFocusable(false);
        historicoNotas.setLineWrap(true);
        historicoNotas.setWrapStyleWord(true);
        historicoNotas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        painelHistorico.add(new JScrollPane(historicoNotas), BorderLayout.CENTER);
        conteudo.add(painelHistorico, BorderLayout.CENTER);

        JButton editarPosicao = new JButton("Editar posição");
        editarPosicao.setBackground(AMARELO);
        editarPosicao.setFocusPainted(false);
        editarPosicao.addActionListener(evento -> editarPosicao());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(editarPosicao, BorderLayout.EAST);
        conteudo.add(rodape, BorderLayout.SOUTH);

        cartao.add(conteudo, BorderLayout.CENTER);
        add(cartao, BorderLayout.CENTER);
    }

    public void mostrarJogador(Jogador jogador) {
        this.jogador = jogador;
        atualizarTela();
    }

    public void mostrarJogador(Jogador jogador, Consumer<Jogador> voltar) {
        this.voltar = voltar;
        mostrarJogador(jogador);
    }

    private void adicionarDado(JPanel painel, String rotulo, JLabel valor) {
        painel.add(new JLabel(rotulo + ":"));
        painel.add(valor);
    }

    private void atualizarTela() {
        if (jogador == null) {
            return;
        }
        EstatisticaJogador estatisticas = jogador.getEstatisticas();
        titulo.setText("Jogador: " + jogador.getNome());
        nome.setText(jogador.getNome());
        id.setText(String.valueOf(jogador.getId()));
        posicao.setText(nomePosicao(jogador.getPosicao()));
        gols.setText(String.valueOf(estatisticas.getGols()));
        assistencias.setText(String.valueOf(estatisticas.getAssistencias()));
        golsSofridos.setText(String.valueOf(estatisticas.getGolsSofridos()));
        vitorias.setText(String.valueOf(estatisticas.getVitorias()));
        titulos.setText(String.valueOf(estatisticas.getTitulos()));
        partidasJogadas.setText(String.valueOf(estatisticas.getPartidasJogadas()));
        notaGeral.setText(String.format("%.2f", jogador.getNotaGeral(jogador.getPosicao())));
        atualizarHistorico();
    }

    private void atualizarHistorico() {
        List<Double> notas = jogador.getPosicao().isLinha()
                ? jogador.getHistoricoNotasNaLinha()
                : jogador.getHistoricoNotasNoGol();
        if (notas.isEmpty()) {
            historicoNotas.setText("Não há histórico de notas.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (int indice = 0; indice < notas.size(); indice++) {
            texto.append("Partida ").append(indice + 1)
                    .append(": ").append(notas.get(indice)).append('\n');
        }
        historicoNotas.setText(texto.toString());
        historicoNotas.setCaretPosition(0);
    }

    private void editarPosicao() {
        Object[] opcoes = {"Goleiro", "Zagueiro", "Meio-campo", "Atacante"};
        int posicaoAtual = indicePosicao(jogador.getPosicao());
        Object selecao = JOptionPane.showInputDialog(
                this,
                "Selecione a nova posição:",
                "Editar posição",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[posicaoAtual]
        );
        if (selecao == null) {
            return;
        }
        try {
            jogador.trocarPosicao(posicaoDeNome(selecao.toString()));
            atualizarTela();
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private int indicePosicao(Posicao posicao) {
        switch (posicao) {
            case goleiro:
                return 0;
            case zagueiro:
                return 1;
            case meioCampo:
                return 2;
            case atacante:
                return 3;
            default:
                throw new IllegalArgumentException("Posição desconhecida: " + posicao);
        }
    }

    private Posicao posicaoDeNome(String nomePosicao) {
        switch (nomePosicao) {
            case "Goleiro":
                return Posicao.goleiro;
            case "Zagueiro":
                return Posicao.zagueiro;
            case "Meio-campo":
                return Posicao.meioCampo;
            case "Atacante":
                return Posicao.atacante;
            default:
                throw new IllegalArgumentException("Posição desconhecida: " + nomePosicao);
        }
    }

    private String nomePosicao(Posicao posicao) {
        switch (posicao) {
            case goleiro:
                return "Goleiro";
            case zagueiro:
                return "Zagueiro";
            case meioCampo:
                return "Meio-campo";
            case atacante:
                return "Atacante";
            default:
                throw new IllegalArgumentException("Posição desconhecida: " + posicao);
        }
    }
}
