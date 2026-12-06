package persistencia;

import jogador.JogadoresCadastrados;
import racha.GerenciadorRachas;

import java.io.Serializable;

public class EstadoAplicacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final JogadoresCadastrados jogadores;
    private final GerenciadorRachas gerenciadorRachas;

    public EstadoAplicacao() {
        jogadores = new JogadoresCadastrados();
        gerenciadorRachas = new GerenciadorRachas(jogadores);
    }

    public JogadoresCadastrados getJogadores() {
        return jogadores;
    }

    public GerenciadorRachas getGerenciadorRachas() {
        return gerenciadorRachas;
    }
}
