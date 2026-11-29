package jogador.estatisticas;

/**
 * Armazena as estatísticas acumuladas de um jogador.
 */
public class EstatisticaJogador {

    private int gols;
    private int assistencias;
    private int golsSofridos;
    private int vitorias;
    private int titulos;
    private int partidasJogadas;

    public EstatisticaJogador() {
    }

    public EstatisticaJogador(int gols, int assistencias, int golsSofridos,
                              int vitorias, int titulos, int partidasJogadas) {
        this.gols = validarNaoNegativo(gols, "gols");
        this.assistencias = validarNaoNegativo(assistencias, "assistências");
        this.golsSofridos = validarNaoNegativo(golsSofridos, "gols sofridos");
        this.vitorias = validarNaoNegativo(vitorias, "vitórias");
        this.titulos = validarNaoNegativo(titulos, "títulos");
        this.partidasJogadas = validarNaoNegativo(partidasJogadas, "partidas jogadas");
    }

    private int validarNaoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException("Estatística não pode ser negativa: " + campo);
        }
        return valor;
    }

    public int getGols() {
        return gols;
    }

    public int getAssistencias() {
        return assistencias;
    }

    public int getGolsSofridos() {
        return golsSofridos;
    }

    public int getVitorias() {
        return vitorias;
    }

    public int getTitulos() {
        return titulos;
    }

    public int getPartidasJogadas() {
        return partidasJogadas;
    }

    @Override
    public String toString() {
        return "EstatisticaJogador{" +
                "gols=" + gols +
                ", assistencias=" + assistencias +
                ", golsSofridos=" + golsSofridos +
                ", vitorias=" + vitorias +
                ", titulos=" + titulos +
                ", partidasJogadas=" + partidasJogadas +
                '}';
    }
}
