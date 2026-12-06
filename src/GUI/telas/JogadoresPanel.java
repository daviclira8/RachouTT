package GUI.telas;

import GUI.Dialogos;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.estatisticas.EstatisticaJogador;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class JogadoresPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private final JogadoresCadastrados jogadores;
    private final Consumer<Jogador> abrirJogador;
    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoNotaInicial = new JTextField(8);
    private final ButtonGroup grupoPosicoes = new ButtonGroup();
    private final List<JRadioButton> botoesPosicao = new ArrayList<>();
    private final JTextField campoBuscaId = new JTextField(10);
    private JTextField campoGols;
    private JTextField campoAssistencias;
    private JTextField campoGolsSofridos;
    private JTextField campoVitorias;
    private JTextField campoTitulos;
    private JTextField campoPartidasJogadas;
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"Nome", "Posição", "ID"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public JogadoresPanel(Runnable voltar, JogadoresCadastrados jogadores,
                          Consumer<Jogador> abrirJogador) {
        super(new BorderLayout(0, 20));
        this.jogadores = jogadores;
        this.abrirJogador = abrirJogador;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        add(criarCabecalho(voltar), BorderLayout.NORTH);
        add(criarConteudo(), BorderLayout.CENTER);
        atualizarTabela(jogadores.listarJogadores());
    }

    private JPanel criarCabecalho(Runnable voltar) {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);

        JLabel titulo = new JLabel("Jogadores");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        cabecalho.add(titulo, BorderLayout.WEST);

        JButton botaoVoltar = new JButton("Voltar ao início");
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.EAST);
        return cabecalho;
    }

    private JSplitPane criarConteudo() {
        JPanel cadastro = criarPainelCadastro();
        JPanel listagem = criarPainelListagem();

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cadastro, listagem);
        divisao.setResizeWeight(0.42);
        divisao.setBorder(null);
        divisao.setContinuousLayout(true);
        return divisao;
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = criarCartao(new BorderLayout(0, 14));
        JLabel titulo = new JLabel("Cadastrar jogador");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        painel.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 7));
        formulario.setOpaque(false);
        formulario.add(new JLabel("Nome"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Posição"));

        JPanel opcoesPosicao = new JPanel(new GridLayout(2, 2, 4, 4));
        opcoesPosicao.setOpaque(false);
        adicionarPosicao(opcoesPosicao, "Goleiro", Posicao.goleiro);
        adicionarPosicao(opcoesPosicao, "Zagueiro", Posicao.zagueiro);
        adicionarPosicao(opcoesPosicao, "Meio-campo", Posicao.meioCampo);
        adicionarPosicao(opcoesPosicao, "Atacante", Posicao.atacante);
        formulario.add(opcoesPosicao);

        formulario.add(new JLabel("Nota inicial (sem histórico)"));
        formulario.add(campoNotaInicial);

        JButton cadastrar = new JButton("Cadastrar jogador");
        cadastrar.setBackground(AMARELO);
        cadastrar.setFocusPainted(false);
        cadastrar.addActionListener(evento -> cadastrarJogador());
        formulario.add(cadastrar);

        painel.add(formulario, BorderLayout.NORTH);
        return painel;
    }

    private void adicionarPosicao(JPanel painel, String rotulo, Posicao posicao) {
        JRadioButton botao = new JRadioButton(rotulo);
        botao.setOpaque(false);
        botao.setActionCommand(posicao.name());
        grupoPosicoes.add(botao);
        botoesPosicao.add(botao);
        painel.add(botao);
    }

    private JPanel criarPainelListagem() {
        JPanel painel = criarCartao(new BorderLayout(0, 12));
        JPanel topo = new JPanel(new BorderLayout(8, 0));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Jogadores cadastrados");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        topo.add(titulo, BorderLayout.WEST);

        JPanel busca = new JPanel(new BorderLayout(6, 0));
        busca.setOpaque(false);
        busca.add(new JLabel("ID:"), BorderLayout.WEST);
        busca.add(campoBuscaId, BorderLayout.CENTER);
        JButton pesquisar = new JButton("Buscar");
        pesquisar.addActionListener(evento -> buscarPorId());
        busca.add(pesquisar, BorderLayout.EAST);
        campoBuscaId.addActionListener(evento -> buscarPorId());
        topo.add(busca, BorderLayout.SOUTH);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloTabela);
        tabela.setFillsViewportHeight(true);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linha = tabela.rowAtPoint(evento.getPoint());
                if (linha < 0) {
                    return;
                }
                long id = ((Number) tabela.getValueAt(linha, 2)).longValue();
                Jogador jogador = jogadores.buscarJogador(id).orElseThrow(
                        () -> new IllegalStateException("O jogador selecionado não está mais cadastrado.")
                );
                abrirJogador.accept(jogador);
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
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return painel;
    }

    private void cadastrarJogador() {
        Posicao posicao = obterPosicaoSelecionada();
        if (posicao == null) {
            Dialogos.mostrarErro(this, new IllegalArgumentException("Selecione a posição do jogador."));
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja cadastrar um jogador com histórico de partidas?",
                "Histórico do jogador",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        try {
            if (resposta == JOptionPane.YES_OPTION) {
                cadastrarVeterano(posicao);
            } else if (resposta == JOptionPane.NO_OPTION) {
                double notaInicial = lerNota(campoNotaInicial.getText(), "Nota inicial");
                jogadores.cadastrarJogador(campoNome.getText(), posicao, notaInicial);
                cadastroConcluido();
            }
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private void cadastrarVeterano(Posicao posicao) {
        String entradaQuantidade = JOptionPane.showInputDialog(
                this, "Quantas partidas deseja informar?", "Histórico", JOptionPane.QUESTION_MESSAGE
        );
        if (entradaQuantidade == null) {
            return;
        }

        int quantidade = lerInteiro(entradaQuantidade, "Quantidade de partidas");

        DefaultTableModel modeloHistorico = criarModeloHistorico(quantidade);
        JTable tabelaHistorico = new JTable(modeloHistorico);
        JPanel formulario = criarFormularioVeterano(tabelaHistorico, quantidade);
        int resposta = JOptionPane.showConfirmDialog(
                this, formulario, "Histórico e estatísticas", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }

        if (tabelaHistorico.isEditing() && !tabelaHistorico.getCellEditor().stopCellEditing()) {
            throw new IllegalArgumentException("Finalize a edição da pontuação antes de confirmar.");
        }

        List<Double> historico = new ArrayList<>();
        for (int linha = 0; linha < quantidade; linha++) {
            historico.add(lerNota(String.valueOf(modeloHistorico.getValueAt(linha, 1)),
                    "Pontuação da partida " + (linha + 1)));
        }

        EstatisticaJogador estatisticas = new EstatisticaJogador(
                lerInteiro(campoGols.getText(), "Gols"),
                lerInteiro(campoAssistencias.getText(), "Assistências"),
                lerInteiro(campoGolsSofridos.getText(), "Gols sofridos"),
                lerInteiro(campoVitorias.getText(), "Vitórias"),
                lerInteiro(campoTitulos.getText(), "Títulos"),
                lerInteiro(campoPartidasJogadas.getText(), "Partidas jogadas")
        );

        jogadores.cadastrarJogador(
                campoNome.getText(),
                posicao,
                posicao.isLinha() ? historico : null,
                posicao.isLinha() ? null : historico,
                estatisticas
        );
        cadastroConcluido();
    }

    private JPanel criarFormularioVeterano(JTable tabelaHistorico, int quantidade) {
        JPanel formulario = new JPanel(new BorderLayout(0, 10));
        formulario.add(new JLabel("Pontuação por partida"), BorderLayout.NORTH);
        tabelaHistorico.setFillsViewportHeight(true);
        JScrollPane rolagemHistorico = new JScrollPane(tabelaHistorico);
        rolagemHistorico.setPreferredSize(new Dimension(340, Math.min(220, Math.max(70, quantidade * 28))));
        formulario.add(rolagemHistorico, BorderLayout.CENTER);

        JPanel estatisticas = new JPanel(new GridLayout(0, 2, 8, 5));
        campoGols = adicionarCampoEstatistica(estatisticas, "Gols");
        campoAssistencias = adicionarCampoEstatistica(estatisticas, "Assistências");
        campoGolsSofridos = adicionarCampoEstatistica(estatisticas, "Gols sofridos");
        campoVitorias = adicionarCampoEstatistica(estatisticas, "Vitórias");
        campoTitulos = adicionarCampoEstatistica(estatisticas, "Títulos");
        campoPartidasJogadas = adicionarCampoEstatistica(estatisticas, "Partidas jogadas");
        formulario.add(new JScrollPane(estatisticas), BorderLayout.SOUTH);
        return formulario;
    }

    private DefaultTableModel criarModeloHistorico(int quantidade) {
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Partida", "Pontuação"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };
        for (int partida = 1; partida <= quantidade; partida++) {
            modelo.addRow(new Object[]{partida, ""});
        }
        return modelo;
    }

    private JTextField adicionarCampoEstatistica(JPanel painel, String rotulo) {
        painel.add(new JLabel(rotulo));
        JTextField campo = new JTextField("0", 6);
        painel.add(campo);
        return campo;
    }

    private double lerNota(String texto, String campo) {
        try {
            double nota = Double.parseDouble(texto.trim().replace(',', '.'));
            Jogador.validarNota(nota);
            return nota;
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(campo + " deve ser um valor numérico.", erro);
        }
    }

    private int lerInteiro(String texto, String campo) {
        int valor;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(campo + " deve ser um número inteiro.", erro);
        }
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
        return valor;
    }

    private Posicao obterPosicaoSelecionada() {
        for (JRadioButton botao : botoesPosicao) {
            if (botao.isSelected()) {
                return Posicao.valueOf(botao.getActionCommand());
            }
        }
        return null;
    }

    private void cadastroConcluido() {
        atualizarTabela(jogadores.listarJogadores());
        campoNome.setText("");
        campoNotaInicial.setText("");
        grupoPosicoes.clearSelection();
        JOptionPane.showMessageDialog(this, "Jogador cadastrado com sucesso.", "Cadastro",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void buscarPorId() {
        String entrada = campoBuscaId.getText().trim();
        if (entrada.isEmpty()) {
            atualizarTabela(jogadores.listarJogadores());
            return;
        }

        try {
            long id = Long.parseLong(entrada);
            Jogador jogador = jogadores.buscarJogador(id).orElseThrow(
                    () -> new IllegalArgumentException("Jogador não encontrado para o ID " + id + ".")
            );
            atualizarTabela(List.of(jogador));
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private void atualizarTabela(List<Jogador> lista) {
        modeloTabela.setRowCount(0);
        lista.stream()
                .sorted(Comparator.comparingLong(Jogador::getId))
                .forEach(jogador -> modeloTabela.addRow(new Object[]{
                        jogador.getNome(), nomePosicao(jogador.getPosicao()), jogador.getId()
                }));
    }

    public void atualizarJogador(Jogador jogador) {
        for (int linha = 0; linha < modeloTabela.getRowCount(); linha++) {
            long id = ((Number) modeloTabela.getValueAt(linha, 2)).longValue();
            if (id == jogador.getId()) {
                modeloTabela.setValueAt(nomePosicao(jogador.getPosicao()), linha, 1);
                return;
            }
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
