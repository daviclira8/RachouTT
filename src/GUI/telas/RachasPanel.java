package GUI.telas;

import GUI.Dialogos;
import racha.GerenciadorRachas;
import racha.Racha;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class RachasPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color AMARELO = new Color(244, 202, 66);

    private final GerenciadorRachas gerenciadorRachas;
    private final JTextField campoData = new JTextField(12);
    private final JTextField campoLocal = new JTextField(18);
    private final JTextField campoCusto = new JTextField(12);
    private final JTextField campoQuantidadeTimes = new JTextField(8);
    private final JTextField campoBuscaId = new JTextField(8);
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"ID", "Data", "Local", "Custo", "Times", "Status"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public RachasPanel(Runnable voltar, GerenciadorRachas gerenciadorRachas, Consumer<Racha> abrirRacha) {
        super(new BorderLayout(0, 20));
        this.gerenciadorRachas = gerenciadorRachas;
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        add(criarCabecalho(voltar), BorderLayout.NORTH);
        add(criarConteudo(abrirRacha), BorderLayout.CENTER);
        atualizarTabela(gerenciadorRachas.getRachas());
    }

    private JPanel criarCabecalho(Runnable voltar) {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);

        JLabel titulo = new JLabel("Rachas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        cabecalho.add(titulo, BorderLayout.WEST);

        JButton botaoVoltar = new JButton("Voltar ao início");
        botaoVoltar.addActionListener(evento -> voltar.run());
        cabecalho.add(botaoVoltar, BorderLayout.EAST);
        return cabecalho;
    }

    private JSplitPane criarConteudo(Consumer<Racha> abrirRacha) {
        JSplitPane divisao = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                criarPainelCadastro(),
                criarPainelListagem(abrirRacha)
        );
        divisao.setResizeWeight(0.42);
        divisao.setBorder(null);
        divisao.setContinuousLayout(true);
        return divisao;
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = criarCartao(new BorderLayout(0, 14));
        JLabel titulo = new JLabel("Criar racha");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        painel.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 7));
        formulario.setOpaque(false);
        formulario.add(new JLabel("Data (AAAA-MM-DD)"));
        formulario.add(campoData);
        formulario.add(new JLabel("Local"));
        formulario.add(campoLocal);
        formulario.add(new JLabel("Custo total"));
        formulario.add(campoCusto);
        formulario.add(new JLabel("Quantidade de times (mínimo 2)"));
        formulario.add(campoQuantidadeTimes);

        JButton criar = new JButton("Criar racha");
        criar.setBackground(AMARELO);
        criar.setFocusPainted(false);
        criar.addActionListener(evento -> criarRacha());
        formulario.add(criar);
        painel.add(formulario, BorderLayout.NORTH);
        return painel;
    }

    private JPanel criarPainelListagem(Consumer<Racha> abrirRacha) {
        JPanel painel = criarCartao(new BorderLayout(0, 12));
        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Rachas cadastrados");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        topo.add(titulo, BorderLayout.NORTH);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busca.setOpaque(false);
        busca.add(new JLabel("ID:"));
        busca.add(campoBuscaId);

        JButton pesquisar = new JButton("Buscar");
        pesquisar.addActionListener(evento -> buscarPorId());
        busca.add(pesquisar);

        JButton proximo = new JButton("Próximo racha");
        proximo.addActionListener(evento -> mostrarProximoRacha());
        busca.add(proximo);
        campoBuscaId.addActionListener(evento -> buscarPorId());
        topo.add(busca, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JTable tabela = new JTable(modeloTabela);
        tabela.setFillsViewportHeight(true);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linha = tabela.rowAtPoint(evento.getPoint());
                if (linha >= 0) {
                    long id = ((Number) tabela.getValueAt(linha, 0)).longValue();
                    abrirRacha.accept(gerenciadorRachas.buscarRacha(id));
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
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return painel;
    }

    private void criarRacha() {
        try {
            LocalDate data = lerData(campoData.getText());
            String local = campoLocal.getText().trim();
            BigDecimal custo = lerCusto(campoCusto.getText());
            int quantidadeTimes = lerQuantidadeTimes(campoQuantidadeTimes.getText());

            Racha racha = gerenciadorRachas.criarRacha(data, local, custo, quantidadeTimes);
            atualizarTabela(gerenciadorRachas.getRachas());
            limparFormulario();
            JOptionPane.showMessageDialog(
                    this,
                    "Racha criado com sucesso. ID: " + racha.getId(),
                    "Cadastro",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException erro) {
            throw new IllegalArgumentException("Data inválida. Use o formato AAAA-MM-DD.", erro);
        }
    }

    private BigDecimal lerCusto(String texto) {
        BigDecimal custo;
        try {
            custo = new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Custo total deve ser um valor numérico.", erro);
        }
        if (custo.signum() < 0) {
            throw new IllegalArgumentException("Custo total não pode ser negativo.");
        }
        return custo;
    }

    private int lerQuantidadeTimes(String texto) {
        int quantidade;
        try {
            quantidade = Integer.parseInt(texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Quantidade de times deve ser um número inteiro.", erro);
        }
        if (quantidade < 2) {
            throw new IllegalArgumentException("Informe pelo menos 2 times.");
        }
        return quantidade;
    }

    private void buscarPorId() {
        String entrada = campoBuscaId.getText().trim();
        if (entrada.isEmpty()) {
            atualizarTabela(gerenciadorRachas.getRachas());
            return;
        }

        try {
            long id = lerId(entrada);
            atualizarTabela(List.of(gerenciadorRachas.buscarRacha(id)));
        } catch (RuntimeException erro) {
            Dialogos.mostrarErro(this, erro);
        }
    }

    private long lerId(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("O ID deve ser um número inteiro.", erro);
        }
    }

    private void mostrarProximoRacha() {
        Optional<Racha> proximo = gerenciadorRachas.getProximoRacha();
        if (proximo.isPresent()) {
            atualizarTabela(List.of(proximo.get()));
        } else {
            atualizarTabela(List.of());
            JOptionPane.showMessageDialog(
                    this,
                    "Não há rachas futuros disponíveis.",
                    "Próximo racha",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void atualizarTabela(List<Racha> rachas) {
        modeloTabela.setRowCount(0);
        rachas.stream()
                .sorted(Comparator.comparingLong(racha -> racha.getId()))
                .forEach(racha -> modeloTabela.addRow(new Object[]{
                        racha.getId(),
                        racha.getData(),
                        racha.getLocal(),
                        racha.getCustoTotal().toPlainString(),
                        racha.getQtdTimes(),
                        racha.getStatus()
                }));
    }

    private void limparFormulario() {
        campoData.setText("");
        campoLocal.setText("");
        campoCusto.setText("");
        campoQuantidadeTimes.setText("");
    }
}
