package GUI.telas;

import GUI.Dialogos;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.Time;
import racha.Racha;
import racha.StatusRacha;
import sorteio.EstrategiaSorteio;
import sorteio.SorteioAleatorio;
import sorteio.SorteioEquilibrado;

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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class RachaDetalhePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private final JogadoresCadastrados cadastro;
    private final JTextField campoBuscaId = new JTextField(8);
    private final JLabel titulo = new JLabel();
    private final JLabel data = new JLabel();
    private final JLabel local = new JLabel();
    private final JLabel custo = new JLabel();
    private final JLabel quantidadeTimes = new JLabel();
    private final JLabel status = new JLabel();
    private final JTextArea resumoTimes = new JTextArea();
    private final List<Jogador> jogadoresExibidos = new ArrayList<>();
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"Nome", "Posição", "ID", "Time", "Confirmado"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 4 && racha != null && racha.getStatus() == StatusRacha.ABERTO;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 4 ? Boolean.class : String.class;
        }

        @Override
        public void setValueAt(Object value, int row, int column) {
            if (column != 4 || row < 0 || row >= jogadoresExibidos.size() || racha == null) {
                return;
            }
            alterarConfirmacao(jogadoresExibidos.get(row), Boolean.TRUE.equals(value));
        }
    };

    private Racha racha;
    private Long filtroId;
    private JButton botaoCriarTimes;

    public RachaDetalhePanel(Runnable voltar, Consumer<Racha> abrirFaseDeGrupos,
                             Consumer<Racha> abrirMataMata, JogadoresCadastrados cadastro) {
        super(new BorderLayout(0, 14));
        this.cadastro = cadastro;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JButton botaoVoltar = new JButton("Voltar aos rachas");
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.WEST);
        cabecalho.add(titulo, BorderLayout.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(cabecalho, BorderLayout.NORTH);

        JSplitPane conteudo = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                criarPainelInformacoes(abrirFaseDeGrupos, abrirMataMata),
                criarPainelJogadores()
        );
        conteudo.setResizeWeight(0.36);
        conteudo.setBorder(null);
        conteudo.setContinuousLayout(true);
        add(conteudo, BorderLayout.CENTER);
    }

    public void mostrarRacha(Racha racha) {
        this.racha = racha;
        filtroId = null;
        campoBuscaId.setText("");
        atualizarTela();
    }

    public void atualizar() {
        atualizarTela();
    }

    private JPanel criarPainelInformacoes(Consumer<Racha> abrirFaseDeGrupos,
                                         Consumer<Racha> abrirMataMata) {
        JPanel painel = criarCartao(new BorderLayout(0, 12));
        JLabel subtitulo = new JLabel("Informações do racha");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        painel.add(subtitulo, BorderLayout.NORTH);

        JPanel dados = new JPanel(new GridLayout(0, 2, 8, 8));
        dados.setOpaque(false);
        adicionarDado(dados, "Data", data);
        adicionarDado(dados, "Local", local);
        adicionarDado(dados, "Custo", custo);
        adicionarDado(dados, "Quantidade de times", quantidadeTimes);
        adicionarDado(dados, "Status", status);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(dados, BorderLayout.NORTH);

        JPanel painelTimes = new JPanel(new BorderLayout(0, 6));
        painelTimes.setOpaque(false);
        JLabel tituloTimes = new JLabel("Times gerados");
        tituloTimes.setFont(new Font("SansSerif", Font.BOLD, 14));
        painelTimes.add(tituloTimes, BorderLayout.NORTH);

        resumoTimes.setEditable(false);
        resumoTimes.setFocusable(false);
        resumoTimes.setLineWrap(true);
        resumoTimes.setWrapStyleWord(true);
        resumoTimes.setFont(new Font("SansSerif", Font.PLAIN, 12));
        resumoTimes.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        painelTimes.add(new JScrollPane(resumoTimes), BorderLayout.CENTER);
        centro.add(painelTimes, BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoesFase = new JPanel(new GridLayout(1, 2, 8, 0));
        botoesFase.setOpaque(false);
        JButton faseGrupos = new JButton("Fase de Grupos");
        faseGrupos.addActionListener(evento -> {
            if (racha != null) {
                abrirFaseDeGrupos.accept(racha);
            }
        });
        JButton mataMata = new JButton("Mata Mata");
        mataMata.addActionListener(evento -> {
            if (racha != null) {
                abrirMataMata.accept(racha);
            }
        });
        botoesFase.add(faseGrupos);
        botoesFase.add(mataMata);
        painel.add(botoesFase, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelJogadores() {
        JPanel painel = criarCartao(new BorderLayout(0, 10));
        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setOpaque(false);

        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        JLabel tituloTabela = new JLabel("Jogadores");
        tituloTabela.setFont(new Font("SansSerif", Font.BOLD, 17));
        acoes.add(tituloTabela, BorderLayout.WEST);

        botaoCriarTimes = new JButton("Criar times");
        botaoCriarTimes.setBackground(AMARELO);
        botaoCriarTimes.setFocusPainted(false);
        botaoCriarTimes.addActionListener(evento -> criarTimes());
        acoes.add(botaoCriarTimes, BorderLayout.EAST);
        topo.add(acoes, BorderLayout.NORTH);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busca.setOpaque(false);
        busca.add(new JLabel("Buscar jogador por ID:"));
        busca.add(campoBuscaId);
        JButton pesquisar = new JButton("Buscar");
        pesquisar.addActionListener(evento -> buscarJogador());
        busca.add(pesquisar);
        campoBuscaId.addActionListener(evento -> buscarJogador());
        topo.add(busca, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloTabela);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(24);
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
        if (racha == null) {
            return;
        }
        titulo.setText("Racha #" + racha.getId());
        data.setText(racha.getData().toString());
        local.setText(racha.getLocal());
        custo.setText("R$ " + racha.getCustoTotal().setScale(2, RoundingMode.HALF_UP));
        quantidadeTimes.setText(String.valueOf(racha.getQtdTimes()));
        status.setText(nomeStatus(racha.getStatus()));
        botaoCriarTimes.setEnabled(racha.getStatus() == StatusRacha.ABERTO);
        atualizarResumoTimes();
        atualizarTabela();
    }

    private void atualizarResumoTimes() {
        StringBuilder texto = new StringBuilder();
        List<Time> times = racha.getTimes();
        if (times.isEmpty()) {
            texto.append("Os times ainda não foram gerados.");
        } else {
            Map<Jogador, Posicao> posicoesConfirmadas = racha.getPosicoesConfirmadas();
            boolean possuiJogadoresDeLinha = racha.getConfirmados().stream()
                    .anyMatch(jogador -> posicoesConfirmadas.get(jogador).isLinha());
            Map<Jogador, BigDecimal> pagamentos = possuiJogadoresDeLinha
                    ? racha.calcularPagamentos()
                    : Map.of();

            for (Time time : times) {
                texto.append(time.getNome()).append('\n');
                for (Jogador jogador : time.getJogadores()) {
                    texto.append("  - ").append(jogador.getNome())
                            .append(" (").append(nomePosicao(jogador)).append(")")
                            .append(" - A pagar: ")
                            .append(formatarPagamento(jogador, posicoesConfirmadas, pagamentos,
                                    possuiJogadoresDeLinha))
                            .append('\n');
                }
                texto.append('\n');
            }
        }
        resumoTimes.setText(texto.toString());
        resumoTimes.setCaretPosition(0);
    }

    private String formatarPagamento(Jogador jogador, Map<Jogador, Posicao> posicoesConfirmadas,
                                     Map<Jogador, BigDecimal> pagamentos,
                                     boolean possuiJogadoresDeLinha) {
        Posicao posicaoConfirmada = posicoesConfirmadas.get(jogador);
        if (posicaoConfirmada == Posicao.goleiro) {
            return formatarMoeda(BigDecimal.ZERO) + " (isento)";
        }
        if (!possuiJogadoresDeLinha) {
            return "não calculado (sem jogadores de linha)";
        }
        BigDecimal valor = pagamentos.get(jogador);
        if (valor == null) {
            throw new IllegalStateException("Pagamento não encontrado para " + jogador.getNome() + ".");
        }
        return formatarMoeda(valor);
    }

    private String formatarMoeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        jogadoresExibidos.clear();

        Map<Long, String> timesDosJogadores = new HashMap<>();
        Map<Long, Integer> ordemDosTimes = new HashMap<>();
        List<Time> times = racha.getTimes();
        for (int indiceTime = 0; indiceTime < times.size(); indiceTime++) {
            Time time = times.get(indiceTime);
            for (Jogador jogador : time.getJogadores()) {
                timesDosJogadores.put(jogador.getId(), time.getNome());
                ordemDosTimes.put(jogador.getId(), indiceTime);
            }
        }

        List<Jogador> jogadores = new ArrayList<>(cadastro.listarJogadores());
        jogadores.sort(Comparator
                .comparingInt((Jogador jogador) ->
                        ordemDosTimes.getOrDefault(jogador.getId(), times.size()))
                .thenComparingLong(Jogador::getId));
        for (Jogador jogador : jogadores) {
            if (filtroId != null && jogador.getId() != filtroId) {
                continue;
            }
            jogadoresExibidos.add(jogador);
            modeloTabela.addRow(new Object[]{
                    jogador.getNome(),
                    nomePosicao(jogador),
                    String.valueOf(jogador.getId()),
                    timesDosJogadores.getOrDefault(jogador.getId(), "Sem time"),
                    racha.getConfirmados().contains(jogador)
            });
        }
    }

    private void buscarJogador() {
        String entrada = campoBuscaId.getText().trim();
        if (entrada.isEmpty()) {
            filtroId = null;
            atualizarTabela();
            return;
        }
        try {
            filtroId = Long.parseLong(entrada);
            atualizarTabela();
        } catch (NumberFormatException erro) {
            filtroId = null;
            Dialogos.mostrarErro(this, new IllegalArgumentException("O ID do jogador deve ser um número inteiro.", erro));
        }
    }

    private void alterarConfirmacao(Jogador jogador, boolean confirmar) {
        try {
            if (confirmar) {
                racha.confirmarPresenca(jogador, jogador.getPosicao());
            } else {
                racha.removerConfirmacao(jogador);
            }
            atualizarTela();
        } catch (RuntimeException erro) {
            atualizarTela();
            Dialogos.mostrarErro(this, erro);
        }
    }

    private void criarTimes() {
        Object[] opcoes = {"Equilibrado", "Aleatório", "Cancelar"};
        int escolha = JOptionPane.showOptionDialog(
                this,
                "Escolha como os times serão sorteados.",
                "Criar times",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );
        if (escolha < 0 || escolha == 2) {
            return;
        }

        List<String> nomesTimes = new ArrayList<>();
        for (int indice = 0; indice < racha.getQtdTimes(); indice++) {
            nomesTimes.add("Time " + rotuloTime(indice));
        }
        EstrategiaSorteio estrategia = escolha == 0
                ? new SorteioEquilibrado()
                : new SorteioAleatorio();
        try {
            racha.sortearTimes(estrategia, nomesTimes);
            atualizarTela();
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private String rotuloTime(int indice) {
        StringBuilder rotulo = new StringBuilder();
        int valor = indice + 1;
        while (valor > 0) {
            valor--;
            rotulo.insert(0, (char) ('A' + valor % 26));
            valor /= 26;
        }
        return rotulo.toString();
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

    private String nomeStatus(StatusRacha status) {
        switch (status) {
            case ABERTO:
                return "Aberto";
            case TIMES_SORTEADOS:
                return "Times sorteados";
            case FASE_DE_GRUPOS:
                return "Fase de grupos";
            case ELIMINATORIAS:
                return "Mata-mata";
            case FINALIZADO:
                return "Finalizado";
            default:
                throw new IllegalArgumentException("Status desconhecido: " + status);
        }
    }
}
