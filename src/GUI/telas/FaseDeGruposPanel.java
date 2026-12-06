package GUI.telas;

import GUI.Dialogos;
import fases.FaseDeGrupos;
import fases.Grupo;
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
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class FaseDeGruposPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private final JLabel titulo = new JLabel();
    private final JLabel statusClassificacao = new JLabel();
    private final JButton botaoIniciar = new JButton("Iniciar fase de grupos");
    private final DefaultTableModel modeloClassificados = criarModelo(
            new Object[]{"Grupo", "Time", "Vitórias", "Empates", "Pontos", "Saldo"}
    );
    private final DefaultTableModel modeloPartidas = criarModelo(
            new Object[]{"ID da partida", "Time A", "Time B", "Grupo", "Placar"}
    );
    private final BiConsumer<Partida, String> abrirPartida;
    private Racha racha;

    public FaseDeGruposPanel(Runnable voltar, BiConsumer<Partida, String> abrirPartida) {
        super(new BorderLayout(0, 14));
        this.abrirPartida = abrirPartida;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cabecalho = new JPanel(new BorderLayout(8, 0));
        cabecalho.setOpaque(false);
        JButton botaoVoltar = new JButton("Voltar ao racha");
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.WEST);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        cabecalho.add(titulo, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        JSplitPane conteudo = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                criarPainelClassificacao(),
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

    private JPanel criarPainelClassificacao() {
        JPanel painel = criarCartao(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);

        JLabel subtitulo = new JLabel("Classificados até o momento");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        topo.add(subtitulo, BorderLayout.NORTH);
        topo.add(statusClassificacao, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloClassificados);
        tabela.setFillsViewportHeight(true);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelPartidas() {
        JPanel painel = criarCartao(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JLabel subtitulo = new JLabel("Partidas da fase de grupos");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        topo.add(subtitulo, BorderLayout.WEST);

        botaoIniciar.setBackground(AMARELO);
        botaoIniciar.setFocusPainted(false);
        botaoIniciar.addActionListener(evento -> iniciarFase());
        topo.add(botaoIniciar, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloPartidas);
        tabela.setFillsViewportHeight(true);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linha = tabela.rowAtPoint(evento.getPoint());
                if (linha < 0) {
                    return;
                }
                int linhaModelo = tabela.convertRowIndexToModel(linha);
                long id = ((Number) modeloPartidas.getValueAt(linhaModelo, 0)).longValue();
                for (Grupo grupo : racha.getFaseDeGrupos().orElseThrow().getGrupos()) {
                    for (Partida partida : grupo.getPartidas()) {
                        if (partida.getId() == id) {
                            abrirPartida.accept(partida, nomeGrupo(grupo.getId()));
                            return;
                        }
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

    private DefaultTableModel criarModelo(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void atualizarTela() {
        modeloClassificados.setRowCount(0);
        modeloPartidas.setRowCount(0);
        if (racha == null) {
            return;
        }

        titulo.setText("Fase de Grupos - Racha #" + racha.getId());
        FaseDeGrupos fase = racha.getFaseDeGrupos().orElse(null);
        if (fase == null) {
            statusClassificacao.setText("A fase ainda não foi iniciada.");
            botaoIniciar.setEnabled(racha.getStatus() == StatusRacha.TIMES_SORTEADOS);
            return;
        }

        boolean definitiva = fase.isConcluida();
        statusClassificacao.setText(definitiva
                ? "Classificação definitiva"
                : "Classificação provisória");
        botaoIniciar.setEnabled(false);

        Map<Time, String> gruposDosTimes = new HashMap<>();
        List<Grupo> grupos = fase.getGrupos();
        for (Grupo grupo : grupos) {
            String nomeGrupo = nomeGrupo(grupo.getId());
            for (Time time : grupo.getTimes()) {
                gruposDosTimes.put(time, nomeGrupo);
            }
        }

        for (Time time : fase.getClassificados()) {
            modeloClassificados.addRow(new Object[]{
                    gruposDosTimes.get(time),
                    time.getNome(),
                    time.getVitorias(),
                    time.getEmpates(),
                    time.getPontos(),
                    time.getSaldo()
            });
        }

        for (Grupo grupo : grupos) {
            String nomeGrupo = nomeGrupo(grupo.getId());
            for (Partida partida : grupo.getPartidas()) {
                modeloPartidas.addRow(new Object[]{
                        partida.getId(),
                        partida.getTimeA().getNome(),
                        partida.getTimeB().getNome(),
                        nomeGrupo,
                        partida.isEncerrada()
                                ? partida.getGolsA() + " x " + partida.getGolsB()
                                : "Não registrado"
                });
            }
        }
    }

    private void iniciarFase() {
        String entradaTimesPorGrupo = JOptionPane.showInputDialog(
                this,
                "Quantos times haverá em cada grupo?",
                "Iniciar fase de grupos",
                JOptionPane.QUESTION_MESSAGE
        );
        if (entradaTimesPorGrupo == null) {
            return;
        }

        String entradaClassificados = JOptionPane.showInputDialog(
                this,
                "Quantos times de cada grupo serão classificados?",
                "Iniciar fase de grupos",
                JOptionPane.QUESTION_MESSAGE
        );
        if (entradaClassificados == null) {
            return;
        }

        int respostaReturno = JOptionPane.showConfirmDialog(
                this,
                "Cada confronto terá turno e returno?",
                "Iniciar fase de grupos",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (respostaReturno == JOptionPane.CLOSED_OPTION || respostaReturno == JOptionPane.CANCEL_OPTION) {
            return;
        }

        try {
            int timesPorGrupo = Integer.parseInt(entradaTimesPorGrupo.trim());
            int classificadosPorGrupo = Integer.parseInt(entradaClassificados.trim());
            racha.iniciarFaseDeGrupos(
                    timesPorGrupo,
                    classificadosPorGrupo,
                    respostaReturno == JOptionPane.YES_OPTION
            );
            atualizarTela();
        } catch (NumberFormatException erro) {
            Dialogos.mostrarErro(this, new IllegalArgumentException(
                    "Informe quantidades inteiras para os times e classificados.", erro
            ));
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private String nomeGrupo(byte id) {
        int valor = id;
        StringBuilder nome = new StringBuilder();
        while (valor > 0) {
            valor--;
            nome.insert(0, (char) ('A' + valor % 26));
            valor /= 26;
        }
        return "Grupo " + nome;
    }
}
