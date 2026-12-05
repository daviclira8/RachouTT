package GUI.telas;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

public abstract class TelaInternaPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color FUNDO = new Color(247, 246, 241);
    private static final Color TEXTO = new Color(35, 35, 35);
    private static final Color TEXTO_SECUNDARIO = new Color(105, 105, 105);
    private static final Color AMARELO = new Color(244, 202, 66);

    protected TelaInternaPanel(String titulo, String descricao, Runnable voltar) {
        super(new BorderLayout(0, 24));
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(30, 38, 28, 38));

        JButton botaoVoltar = new JButton("Voltar ao início");
        botaoVoltar.setFont(new Font("SansSerif", Font.BOLD, 12));
        botaoVoltar.setForeground(TEXTO);
        botaoVoltar.setBackground(AMARELO);
        botaoVoltar.setFocusPainted(false);
        botaoVoltar.setMargin(new Insets(9, 14, 9, 14));
        botaoVoltar.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        botaoVoltar.addActionListener(evento -> voltar.run());
        add(botaoVoltar, BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 14));
        conteudo.setBackground(Color.WHITE);
        conteudo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 228, 219)),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        JLabel tituloTela = new JLabel(titulo);
        tituloTela.setFont(new Font("SansSerif", Font.BOLD, 26));
        tituloTela.setForeground(TEXTO);
        conteudo.add(tituloTela, BorderLayout.NORTH);

        JTextArea textoDescricao = new JTextArea(descricao);
        textoDescricao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textoDescricao.setForeground(TEXTO_SECUNDARIO);
        textoDescricao.setOpaque(false);
        textoDescricao.setEditable(false);
        textoDescricao.setFocusable(false);
        textoDescricao.setLineWrap(true);
        textoDescricao.setWrapStyleWord(true);
        textoDescricao.setBorder(null);
        conteudo.add(textoDescricao, BorderLayout.CENTER);

        add(conteudo, BorderLayout.CENTER);
    }
}
