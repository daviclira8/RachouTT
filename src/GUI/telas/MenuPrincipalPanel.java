package GUI.telas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

public class MenuPrincipalPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color TEXTO = new Color(35, 35, 35);
    private static final Color TEXTO_SECUNDARIO = new Color(105, 105, 105);
    private static final Color AMARELO = new Color(244, 202, 66);
    private static final Color BORDA = new Color(230, 228, 219);
    private static final Color BRANCO = Color.WHITE;

    public MenuPrincipalPanel(Runnable abrirJogadores, Runnable abrirRachas, Runnable abrirRank) {
        super(new BorderLayout(0, 24));
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(30, 38, 28, 38));

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarConteudo(abrirJogadores, abrirRachas, abrirRank), BorderLayout.CENTER);
    }

    private JPanel criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);

        JLabel marca = new JLabel("RACHA DO TT");
        marca.setFont(new Font("SansSerif", Font.BOLD, 15));
        marca.setForeground(TEXTO);
        cabecalho.add(marca, BorderLayout.WEST);

        JLabel contexto = new JLabel("GESTÃO DE RACHAS");
        contexto.setFont(new Font("SansSerif", Font.BOLD, 10));
        contexto.setForeground(TEXTO_SECUNDARIO);
        cabecalho.add(contexto, BorderLayout.EAST);

        return cabecalho;
    }

    private JPanel criarConteudo(Runnable abrirJogadores, Runnable abrirRachas, Runnable abrirRank) {
        JPanel conteudo = new JPanel();
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Seu racha, mais organizado.");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        conteudo.add(titulo);
        conteudo.add(Box.createVerticalStrut(10));

        JTextArea descricao = new JTextArea(
                "Organize seus rachas do início ao fim: cadastre jogadores, monte e sorteie times, "
                        + "acompanhe partidas e consulte estatísticas e rankings."
        );
        descricao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descricao.setForeground(TEXTO_SECUNDARIO);
        descricao.setOpaque(false);
        descricao.setEditable(false);
        descricao.setFocusable(false);
        descricao.setLineWrap(true);
        descricao.setWrapStyleWord(true);
        descricao.setRows(2);
        descricao.setBorder(null);
        descricao.setAlignmentX(LEFT_ALIGNMENT);
        conteudo.add(descricao);
        conteudo.add(Box.createVerticalStrut(28));

        JPanel cartoes = new JPanel(new GridLayout(1, 3, 16, 0));
        cartoes.setOpaque(false);
        cartoes.setAlignmentX(LEFT_ALIGNMENT);
        cartoes.add(criarCartao(
                "Jogadores",
                "Cadastre, consulte e organize os jogadores do seu racha.",
                "Abrir jogadores",
                abrirJogadores
        ));
        cartoes.add(criarCartao(
                "Rachas",
                "Crie rachas e acompanhe os jogos organizados.",
                "Abrir rachas",
                abrirRachas
        ));
        cartoes.add(criarCartao(
                "Rank",
                "Veja os destaques e o desempenho dos jogadores.",
                "Ver ranking",
                abrirRank
        ));

        conteudo.add(cartoes);
        return conteudo;
    }

    private JPanel criarCartao(String titulo, String descricao, String textoBotao, Runnable acao) {
        JPanel cartao = new JPanel();
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBackground(BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel nome = new JLabel(titulo);
        nome.setFont(new Font("SansSerif", Font.BOLD, 18));
        nome.setForeground(TEXTO);
        nome.setAlignmentX(LEFT_ALIGNMENT);
        cartao.add(nome);
        cartao.add(Box.createVerticalStrut(10));

        JTextArea detalhe = new JTextArea(descricao);
        detalhe.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detalhe.setForeground(TEXTO_SECUNDARIO);
        detalhe.setOpaque(false);
        detalhe.setEditable(false);
        detalhe.setFocusable(false);
        detalhe.setLineWrap(true);
        detalhe.setWrapStyleWord(true);
        detalhe.setRows(3);
        detalhe.setBorder(null);
        detalhe.setAlignmentX(LEFT_ALIGNMENT);
        cartao.add(detalhe);
        cartao.add(Box.createVerticalGlue());

        JButton botao = new JButton(textoBotao);
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        botao.setForeground(TEXTO);
        botao.setBackground(AMARELO);
        botao.setFocusPainted(false);
        botao.setMargin(new Insets(10, 14, 10, 14));
        botao.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botao.addActionListener(evento -> acao.run());
        cartao.add(botao);

        return cartao;
    }
}
