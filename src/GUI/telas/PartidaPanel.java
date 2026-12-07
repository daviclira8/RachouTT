package GUI.telas;

import GUI.Dialogos;
import fases.Partida;
import jogador.Jogador;
import jogador.Time;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public class PartidaPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);

    private final JLabel titulo = new JLabel();
    private final JLabel grupo = new JLabel();
    private final JLabel placar = new JLabel();
    private final JLabel estado = new JLabel();
    private final JTextArea golsPorJogador = new JTextArea();
    private final JTextField campoBuscaId = new JTextField(8);
    private final DefaultTableModel modeloJogadores = new DefaultTableModel(
            new Object[]{"Nome", "ID", "Posição", "Gols"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<Jogador> jogadoresPorLinha = new ArrayList<>();

    private Partida partida;
    private String nomeGrupo;
    private Long filtroId;
    private Runnable voltar;
    private Runnable atualizarFase = () -> { };

    public PartidaPanel(Runnable voltar) {
        super(new BorderLayout(0, 14));
        this.voltar = voltar;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JButton botaoVoltar = new JButton("Voltar às partidas");
        botaoVoltar.addActionListener(evento -> this.voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.WEST);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        cabecalho.add(titulo, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        JSplitPane conteudo = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                criarPainelInformacoes(),
                criarPainelJogadores()
        );
        conteudo.setResizeWeight(0.38);
        conteudo.setBorder(null);
        conteudo.setContinuousLayout(true);
        add(conteudo, BorderLayout.CENTER);
    }

    public void mostrarPartida(Partida partida, String nomeGrupo) {
        this.partida = partida;
        this.nomeGrupo = nomeGrupo;
        filtroId = null;
        campoBuscaId.setText("");
        atualizarTela();
    }

    public void mostrarPartida(Partida partida, String nomeGrupo, Runnable voltar) {
        mostrarPartida(partida, nomeGrupo, voltar, () -> { });
    }

    public void mostrarPartida(Partida partida, String nomeGrupo, Runnable voltar, Runnable atualizarFase) {
        this.voltar = voltar;
        this.atualizarFase = atualizarFase;
        mostrarPartida(partida, nomeGrupo);
    }

    private JPanel criarPainelInformacoes() {
        JPanel painel = criarCartao(new BorderLayout(0, 12));
        JLabel subtitulo = new JLabel("Informações da partida");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        painel.add(subtitulo, BorderLayout.NORTH);

        JPanel informacoes = new JPanel(new GridLayout(0, 2, 8, 8));
        informacoes.setOpaque(false);
        adicionarDado(informacoes, "Grupo / etapa", grupo);
        adicionarDado(informacoes, "Placar", placar);
        adicionarDado(informacoes, "Estado", estado);

        JPanel detalhes = new JPanel(new BorderLayout(0, 8));
        detalhes.setOpaque(false);
        detalhes.add(informacoes, BorderLayout.NORTH);

        JPanel painelJogadores = new JPanel(new BorderLayout(0, 6));
        painelJogadores.setOpaque(false);
        JLabel subtituloJogadores = new JLabel("Gols por jogador");
        subtituloJogadores.setFont(new Font("SansSerif", Font.BOLD, 14));
        painelJogadores.add(subtituloJogadores, BorderLayout.NORTH);

        golsPorJogador.setEditable(false);
        golsPorJogador.setFocusable(false);
        golsPorJogador.setLineWrap(true);
        golsPorJogador.setWrapStyleWord(true);
        golsPorJogador.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        painelJogadores.add(new JScrollPane(golsPorJogador), BorderLayout.CENTER);
        detalhes.add(painelJogadores, BorderLayout.CENTER);
        painel.add(detalhes, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelJogadores() {
        JPanel painel = criarCartao(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);

        JLabel subtitulo = new JLabel("Jogadores por time (clique para registrar/corrigir)");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        topo.add(subtitulo, BorderLayout.NORTH);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busca.setOpaque(false);
        busca.add(new JLabel("Buscar por ID:"));
        busca.add(campoBuscaId);
        JButton pesquisar = new JButton("Buscar");
        pesquisar.addActionListener(evento -> buscarPorId());
        busca.add(pesquisar);
        campoBuscaId.addActionListener(evento -> buscarPorId());
        topo.add(busca, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloJogadores);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(24);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linhaView = tabela.rowAtPoint(evento.getPoint());
                if (linhaView < 0) {
                    return;
                }
                int linhaModelo = tabela.convertRowIndexToModel(linhaView);
                Jogador jogador = jogadoresPorLinha.get(linhaModelo);
                if (jogador != null) {
                    registrarDesempenho(jogador);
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
        if (partida == null) {
            return;
        }

        titulo.setText("Partida #" + partida.getId());
        grupo.setText(nomeGrupo);
        estado.setText(partida.isEncerrada() ? "Encerrada" : "Em andamento");
        String textoPlacar = calcularGols(partida.getTimeA()) + " x " + calcularGols(partida.getTimeB());
        if (partida.getVencedorPenaltis().isPresent()) {
            textoPlacar += " (pênaltis: " + partida.getVencedorPenaltis().get().getNome() + ")";
        }
        placar.setText(textoPlacar);
        atualizarGolsPorJogador();
        atualizarTabela();
    }

    private void atualizarGolsPorJogador() {
        StringBuilder texto = new StringBuilder();
        adicionarGolsDoTime(texto, partida.getTimeA());
        texto.append('\n');
        adicionarGolsDoTime(texto, partida.getTimeB());
        golsPorJogador.setText(texto.toString());
        golsPorJogador.setCaretPosition(0);
    }

    private void adicionarGolsDoTime(StringBuilder texto, Time time) {
        texto.append(time.getNome()).append('\n');
        List<Jogador> jogadores = new ArrayList<>(time.getJogadores());
        jogadores.sort((primeiro, segundo) -> Long.compare(primeiro.getId(), segundo.getId()));
        for (Jogador jogador : jogadores) {
            OptionalInt gols = partida.getGolsDoJogador(jogador);
            texto.append("  ").append(jogador.getNome()).append(": ")
                    .append(gols.isPresent() ? gols.getAsInt() : "Não registrado")
                    .append('\n');
        }
    }

    private void atualizarTabela() {
        modeloJogadores.setRowCount(0);
        jogadoresPorLinha.clear();
        adicionarJogadoresDoTime(partida.getTimeA());
        adicionarJogadoresDoTime(partida.getTimeB());
    }

    private void adicionarJogadoresDoTime(Time time) {
        List<Jogador> jogadores = new ArrayList<>(time.getJogadores());
        jogadores.sort((primeiro, segundo) -> Long.compare(primeiro.getId(), segundo.getId()));

        List<Jogador> correspondentes = new ArrayList<>();
        for (Jogador jogador : jogadores) {
            if (filtroId == null || jogador.getId() == filtroId) {
                correspondentes.add(jogador);
            }
        }
        if (correspondentes.isEmpty()) {
            return;
        }

        adicionarLinha(null, time.getNome(), "", "", "");
        for (Jogador jogador : correspondentes) {
            OptionalInt gols = partida.getGolsDoJogador(jogador);
            adicionarLinha(
                    jogador,
                    jogador.getNome(),
                    String.valueOf(jogador.getId()),
                    nomePosicao(jogador),
                    gols.isPresent() ? String.valueOf(gols.getAsInt()) : "Não registrado"
            );
        }
    }

    private void adicionarLinha(Jogador jogador, String nome, String id, String posicao, String gols) {
        jogadoresPorLinha.add(jogador);
        modeloJogadores.addRow(new Object[]{nome, id, posicao, gols});
    }

    private int calcularGols(Time time) {
        int gols = 0;
        for (Jogador jogador : time.getJogadores()) {
            OptionalInt golsJogador = partida.getGolsDoJogador(jogador);
            if (golsJogador.isPresent()) {
                gols = Math.addExact(gols, golsJogador.getAsInt());
            }
        }
        return gols;
    }

    private void buscarPorId() {
        String entrada = campoBuscaId.getText().trim();
        if (entrada.isEmpty()) {
            filtroId = null;
            atualizarTabela();
            return;
        }
        try {
            long id = Long.parseLong(entrada);
            boolean jogadorNaPartida = partida.getTimeA().getJogadores().stream()
                    .anyMatch(jogador -> jogador.getId() == id)
                    || partida.getTimeB().getJogadores().stream()
                    .anyMatch(jogador -> jogador.getId() == id);
            if (!jogadorNaPartida) {
                throw new IllegalArgumentException("Nenhum jogador desta partida possui o ID " + id + ".");
            }
            filtroId = id;
            atualizarTabela();
        } catch (NumberFormatException erro) {
            Dialogos.mostrarErro(this, new IllegalArgumentException(
                    "O ID do jogador deve ser um número inteiro.", erro
            ));
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private void registrarDesempenho(Jogador jogador) {
        if (partida.isEncerrada()) {
            JOptionPane.showMessageDialog(
                    this,
                    "A partida já foi encerrada.",
                    "Partida encerrada",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        boolean corrigindo = partida.getGolsDoJogador(jogador).isPresent();
        if (corrigindo && JOptionPane.showConfirmDialog(
                    this,
                    "As estatísticas deste jogador já foram registradas. Deseja corrigi-las?",
                    "Corrigir desempenho",
                    JOptionPane.YES_NO_OPTION
            ) != JOptionPane.YES_OPTION) {
            return;
        }

        Integer gols = pedirEstatistica(jogador, "Gols marcados");
        if (gols == null) {
            return;
        }
        Integer assistencias = pedirEstatistica(jogador, "Assistências");
        if (assistencias == null) {
            return;
        }
        Integer golsSofridos = pedirEstatistica(jogador, "Gols sofridos");
        if (golsSofridos == null) {
            return;
        }

        Time time = partida.getTimeA().getJogadores().contains(jogador)
                ? partida.getTimeA()
                : partida.getTimeB();
        try {
            boolean todosDemaisDesempenhosRegistrados = todosDesempenhosRegistradosExceto(jogador);
            int golsA = calcularGolsAposDesempenho(partida.getTimeA(), jogador, gols, corrigindo);
            int golsB = calcularGolsAposDesempenho(partida.getTimeB(), jogador, gols, corrigindo);
            Time vencedorPenaltis = null;
            if (todosDemaisDesempenhosRegistrados && partida.isMataMata() && golsA == golsB) {
                vencedorPenaltis = pedirVencedorPenaltis();
                if (vencedorPenaltis == null) {
                    atualizarTela();
                    return;
                }
            }

            if (corrigindo) {
                partida.corrigirDesempenhoPartidaJogador(jogador, gols, assistencias, golsSofridos, time);
            } else {
                partida.registrarDesempenhoPartidaJogador(jogador, gols, assistencias, golsSofridos, time);
            }
            if (todosDemaisDesempenhosRegistrados) {
                partida.registrarResultado(
                        golsA,
                        golsB,
                        vencedorPenaltis
                );
            }
            atualizarTela();
            atualizarFase.run();
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
            atualizarTela();
        }
    }

    private int calcularGolsAposDesempenho(Time time, Jogador jogador, int gols, boolean corrigindo) {
        int total = calcularGols(time);
        if (corrigindo) {
            total -= partida.getGolsDoJogador(jogador).orElseThrow();
        }
        if (time.getJogadores().contains(jogador)) {
            return Math.addExact(total, gols);
        }
        return total;
    }

    private Time pedirVencedorPenaltis() {
        Object[] opcoes = {partida.getTimeA().getNome(), partida.getTimeB().getNome()};
        int escolha = JOptionPane.showOptionDialog(
                this,
                "A partida terminou empatada. Qual time venceu nos pênaltis?",
                "Desempate por pênaltis",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );
        if (escolha == 0) {
            return partida.getTimeA();
        }
        if (escolha == 1) {
            return partida.getTimeB();
        }
        return null;
    }

    private Integer pedirEstatistica(Jogador jogador, String estatistica) {
        while (true) {
            String entrada = JOptionPane.showInputDialog(
                    this,
                    estatistica + " de " + jogador.getNome() + ":",
                    "Registrar desempenho",
                    JOptionPane.QUESTION_MESSAGE
            );
            if (entrada == null) {
                return null;
            }
            try {
                int valor = Integer.parseInt(entrada.trim());
                if (valor < 0) {
                    throw new IllegalArgumentException(estatistica + " não pode ser negativo.");
                }
                return valor;
            } catch (NumberFormatException erro) {
                Dialogos.mostrarErro(this, new IllegalArgumentException(
                        estatistica + " deve ser um número inteiro.", erro
                ));
            } catch (IllegalArgumentException erro) {
                Dialogos.mostrarErro(this, erro);
            }
        }
    }

    private boolean todosDesempenhosRegistradosExceto(Jogador jogadorIgnorado) {
        for (Jogador jogador : partida.getTimeA().getJogadores()) {
            if (!jogador.equals(jogadorIgnorado) && !partida.getGolsDoJogador(jogador).isPresent()) {
                return false;
            }
        }
        for (Jogador jogador : partida.getTimeB().getJogadores()) {
            if (!jogador.equals(jogadorIgnorado) && !partida.getGolsDoJogador(jogador).isPresent()) {
                return false;
            }
        }
        return true;
    }

    private String nomePosicao(Jogador jogador) {
        switch (jogador.getPosicao()) {
            case goleiro:
                return "Goleiro";
            case zagueiro:
                return "Zagueiro";
            case meioCampo:
                return "Meio-campo";
            case atacante:
                return "Atacante";
            default:
                throw new IllegalArgumentException("Posição desconhecida: " + jogador.getPosicao());
        }
    }
}
