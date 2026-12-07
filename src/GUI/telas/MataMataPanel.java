package GUI.telas;

import GUI.Dialogos;
import fases.MataMata;
import fases.Partida;
import jogador.Time;
import racha.Racha;
import racha.StatusRacha;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;

public class MataMataPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private final JLabel titulo = new JLabel();
    private final JLabel rodadaAtual = new JLabel();
    private final JLabel campeao = new JLabel();
    private final JLabel estado = new JLabel();
    private final JTextArea resumoChave = new JTextArea();
    private final JButton botaoIniciar = new JButton("Iniciar Mata-Mata");
    private final JButton botaoAvancar = new JButton("Avançar rodada");
    private final DefaultTableModel modeloPartidas = new DefaultTableModel(
            new Object[]{"Rodada", "ID", "Time A", "Time B", "Placar", "Estado"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final BiConsumer<Partida, String> abrirPartida;
    private Racha racha;

    public MataMataPanel(Runnable voltar, BiConsumer<Partida, String> abrirPartida) {
        super(new BorderLayout(0, 14));
        this.abrirPartida = abrirPartida;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JButton botaoVoltar = new JButton("Voltar ao racha");
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.WEST);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        cabecalho.add(titulo, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        JSplitPane conteudo = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                criarPainelResumo(),
                criarPainelPartidas()
        );
        conteudo.setResizeWeight(0.38);
        conteudo.setBorder(null);
        conteudo.setContinuousLayout(true);
        add(conteudo, BorderLayout.CENTER);
    }

    public void mostrarRacha(Racha racha) {
        this.racha = racha;
        atualizarTela();
    }

    public void atualizar() {
        atualizarTela();
    }

    private JPanel criarPainelResumo() {
        JPanel painel = criarCartao(new BorderLayout(0, 12));
        JLabel subtitulo = new JLabel("Estado do Mata-Mata");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        painel.add(subtitulo, BorderLayout.NORTH);

        JPanel dados = new JPanel(new GridLayout(0, 2, 8, 8));
        dados.setOpaque(false);
        adicionarDado(dados, "Rodada atual", rodadaAtual);
        adicionarDado(dados, "Campeão", campeao);
        adicionarDado(dados, "Estado", estado);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(dados, BorderLayout.NORTH);
        JLabel tituloChave = new JLabel("Resultados por rodada");
        tituloChave.setFont(new Font("SansSerif", Font.BOLD, 14));

        resumoChave.setEditable(false);
        resumoChave.setFocusable(false);
        resumoChave.setLineWrap(true);
        resumoChave.setWrapStyleWord(true);
        resumoChave.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel painelChave = new JPanel(new BorderLayout(0, 6));
        painelChave.setOpaque(false);
        painelChave.add(tituloChave, BorderLayout.NORTH);
        painelChave.add(new JScrollPane(resumoChave), BorderLayout.CENTER);
        centro.add(painelChave, BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelPartidas() {
        JPanel painel = criarCartao(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JLabel subtitulo = new JLabel("Partidas");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        topo.add(subtitulo, BorderLayout.WEST);

        JPanel acoes = new JPanel(new GridLayout(1, 2, 8, 0));
        acoes.setOpaque(false);
        botaoIniciar.setBackground(AMARELO);
        botaoIniciar.setFocusPainted(false);
        botaoIniciar.addActionListener(evento -> iniciarMataMata());
        botaoAvancar.addActionListener(evento -> avancarRodada());
        acoes.add(botaoIniciar);
        acoes.add(botaoAvancar);
        topo.add(acoes, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloPartidas);
        tabela.setFillsViewportHeight(true);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linha = tabela.rowAtPoint(evento.getPoint());
                if (linha < 0 || racha == null) {
                    return;
                }
                int linhaModelo = tabela.convertRowIndexToModel(linha);
                long id = ((Number) modeloPartidas.getValueAt(linhaModelo, 1)).longValue();
                MataMata fase = racha.getFaseEliminatoria().orElse(null);
                if (fase == null) {
                    return;
                }
                for (Partida partida : fase.getPartidas()) {
                    if (partida.getId() == id) {
                        abrirPartida.accept(partida, nomeEtapa(partida, fase));
                        return;
                    }
                }
            }
        });
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarCartao(BorderLayout layout) {
        JPanel painel = new JPanel(layout);
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        return painel;
    }

    private void adicionarDado(JPanel painel, String rotulo, JLabel valor) {
        painel.add(new JLabel(rotulo + ":"));
        painel.add(valor);
    }

    private void atualizarTela() {
        modeloPartidas.setRowCount(0);
        resumoChave.setText("");
        if (racha == null) {
            return;
        }

        titulo.setText("Mata-Mata - Racha #" + racha.getId());
        MataMata fase = racha.getFaseEliminatoria().orElse(null);
        botaoIniciar.setEnabled(fase == null && racha.getStatus() == StatusRacha.FASE_DE_GRUPOS);
        botaoAvancar.setEnabled(false);

        if (fase == null) {
            rodadaAtual.setText("-");
            campeao.setText("A definir");
            estado.setText(racha.getStatus() == StatusRacha.FASE_DE_GRUPOS
                    ? "Aguardando início"
                    : "Conclua a fase de grupos para iniciar");
            resumoChave.setText("O Mata-Mata ainda não foi iniciado.");
            return;
        }

        List<Partida> partidas = fase.getPartidas();
        int totalRodadas = fase.getRodadaAtual();
        rodadaAtual.setText(String.valueOf(totalRodadas));
        boolean concluida = fase.isConcluida();
        if (concluida && racha.getStatus() == StatusRacha.ELIMINATORIAS) {
            try {
                racha.finalizar();
            } catch (RuntimeException erro) {
                Dialogos.mostrarErro(this, erro);
            }
        }
        campeao.setText(fase.getCampeao().map(Time::getNome).orElse("A definir"));
        estado.setText(concluida ? "Concluído" : "Em andamento");
        botaoAvancar.setEnabled(!concluida && rodadaAtualConcluida(fase));

        int partidasRodadaAtual = partidasNaRodadaAtual(partidas.size(), totalRodadas);
        int indicePartida = 0;
        StringBuilder resumo = new StringBuilder();
        for (int rodada = 1; rodada <= totalRodadas; rodada++) {
            int partidasNestaRodada = partidasRodadaAtual * (1 << (totalRodadas - rodada));
            resumo.append("Rodada ").append(rodada).append('\n');
            for (int indice = 0; indice < partidasNestaRodada; indice++) {
                Partida partida = partidas.get(indicePartida++);
                String placar = partida.isEncerrada()
                        ? partida.getGolsA() + " x " + partida.getGolsB()
                        : "Não registrado";
                if (partida.getVencedorPenaltis().isPresent()) {
                    placar += " (pênaltis: " + partida.getVencedorPenaltis().get().getNome() + ")";
                }
                modeloPartidas.addRow(new Object[]{
                        nomeEtapa(partida, fase),
                        partida.getId(),
                        partida.getTimeA().getNome(),
                        partida.getTimeB().getNome(),
                        placar,
                        partida.isEncerrada() ? "Encerrada" : "Pendente"
                });
                resumo.append("  ")
                        .append(partida.getTimeA().getNome()).append(" ")
                        .append(placar).append(" ")
                        .append(partida.getTimeB().getNome()).append('\n');
            }
            resumo.append('\n');
        }
        if (concluida) {
            resumo.append("Campeão: ").append(fase.getCampeao().orElseThrow().getNome());
        }
        resumoChave.setText(resumo.toString());
        resumoChave.setCaretPosition(0);
    }

    private void iniciarMataMata() {
        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja iniciar o Mata-Mata com os classificados da fase de grupos?",
                "Iniciar Mata-Mata",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            racha.iniciarEliminatorias();
            atualizarTela();
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private void avancarRodada() {
        MataMata fase = racha.getFaseEliminatoria().orElse(null);
        if (fase == null) {
            return;
        }
        try {
            fase.avancarRodada();
            atualizarTela();
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private boolean rodadaAtualConcluida(MataMata fase) {
        List<Partida> partidas = fase.getPartidas();
        int rodada = fase.getRodadaAtual();
        int quantidadeRodadaAtual = partidasNaRodadaAtual(partidas.size(), rodada);
        int indiceInicial = partidas.size() - quantidadeRodadaAtual;
        for (int indice = indiceInicial; indice < partidas.size(); indice++) {
            if (!partidas.get(indice).isEncerrada()) {
                return false;
            }
        }
        return quantidadeRodadaAtual > 0;
    }

    private int partidasNaRodadaAtual(int totalPartidas, int rodadaAtual) {
        long fator = (1L << rodadaAtual) - 1;
        return (int) (totalPartidas / fator);
    }

    private String nomeEtapa(Partida partida, MataMata fase) {
        if (partida.isFinal()) {
            return "Final";
        }
        int indice = fase.getPartidas().indexOf(partida);
        int rodada = 1;
        int partidasRodadaAtual = partidasNaRodadaAtual(
                fase.getPartidas().size(),
                fase.getRodadaAtual()
        );
        int restantes = partidasRodadaAtual * (1 << (fase.getRodadaAtual() - 1));
        while (indice >= restantes && rodada < fase.getRodadaAtual()) {
            indice -= restantes;
            restantes /= 2;
            rodada++;
        }
        return "Rodada " + rodada;
    }
}
