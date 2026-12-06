package GUI.telas;

import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.estatisticas.LiderEstatistica;
import jogador.estatisticas.TipoEstatistica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class RankPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);
    private static final TipoEstatistica[] TIPOS = {
            TipoEstatistica.Titulo,
            TipoEstatistica.Vices,
            TipoEstatistica.GolsMarcados,
            TipoEstatistica.Assistencias,
            TipoEstatistica.MenosGolsSofridos,
            TipoEstatistica.MaiorNotaGeral
    };

    private final JogadoresCadastrados jogadores;
    private final Consumer<Jogador> abrirJogador;
    private final Map<TipoEstatistica, DefaultTableModel> modelos = new EnumMap<>(TipoEstatistica.class);

    public RankPanel(Runnable voltar, JogadoresCadastrados jogadores,
                     Consumer<Jogador> abrirJogador) {
        super(new BorderLayout(0, 16));
        this.jogadores = jogadores;
        this.abrirJogador = abrirJogador;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JLabel titulo = new JLabel("Rankings");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        cabecalho.add(titulo, BorderLayout.WEST);

        JButton botaoVoltar = new JButton("Voltar ao início");
        botaoVoltar.setBackground(AMARELO);
        botaoVoltar.setFocusPainted(false);
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.EAST);
        add(cabecalho, BorderLayout.NORTH);

        JPanel rankings = new JPanel(new GridLayout(2, 3, 12, 12));
        rankings.setOpaque(false);
        for (TipoEstatistica tipo : TIPOS) {
            rankings.add(criarCartao(tipo));
        }
        add(rankings, BorderLayout.CENTER);
        atualizarRankings();
    }

    public void atualizarRankings() {
        for (TipoEstatistica tipo : TIPOS) {
            DefaultTableModel modelo = modelos.get(tipo);
            if (modelo == null) {
                continue;
            }
            modelo.setRowCount(0);
            LiderEstatistica lider = new LiderEstatistica(tipo, jogadores);
            List<Jogador> ranking = lider.getRanking();
            if (tipo == TipoEstatistica.MenosGolsSofridos) {
                ranking = ranking.stream()
                        .filter(jogador -> jogador.getPosicao() == Posicao.goleiro)
                        .toList();
            }
            for (int indice = 0; indice < ranking.size(); indice++) {
                Jogador jogador = ranking.get(indice);
                modelo.addRow(new Object[]{
                        indice + 1,
                        jogador.getNome(),
                        nomePosicao(jogador),
                        jogador.getId(),
                        formatarValor(tipo, lider.valorDe(jogador))
                });
            }
        }
    }

    private JPanel criarCartao(TipoEstatistica tipo) {
        JPanel cartao = new JPanel(new BorderLayout(0, 8));
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titulo = new JLabel(nomeRanking(tipo));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        cartao.add(titulo, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"#", "Jogador", "Posição", "ID", "Valor"}, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelos.put(tipo, modelo);
        JTable tabela = new JTable(modelo);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(21);
        tabela.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tabela.getColumnModel().getColumn(0).setPreferredWidth(28);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(42);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(55);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linhaView = tabela.rowAtPoint(evento.getPoint());
                if (linhaView < 0) {
                    return;
                }
                int linhaModelo = tabela.convertRowIndexToModel(linhaView);
                long id = ((Number) modelo.getValueAt(linhaModelo, 3)).longValue();
                Jogador jogador = jogadores.buscarJogador(id).orElseThrow(
                        () -> new IllegalStateException(
                                "O jogador selecionado não está mais cadastrado."
                        )
                );
                abrirJogador.accept(jogador);
            }
        });
        cartao.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return cartao;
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

    private String nomeRanking(TipoEstatistica tipo) {
        switch (tipo) {
            case Titulo:
                return "Títulos";
            case Vices:
                return "Vices";
            case GolsMarcados:
                return "Gols marcados";
            case Assistencias:
                return "Assistências";
            case MenosGolsSofridos:
                return "Menos gols sofridos";
            case MaiorNotaGeral:
                return "Maior nota geral";
            default:
                throw new IllegalArgumentException("Tipo de ranking desconhecido: " + tipo);
        }
    }

    private String formatarValor(TipoEstatistica tipo, double valor) {
        if (tipo == TipoEstatistica.MaiorNotaGeral) {
            return String.format("%.2f", valor);
        }
        return String.valueOf((int) valor);
    }
}
