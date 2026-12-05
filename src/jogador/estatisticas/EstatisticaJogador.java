package jogador.estatisticas;

/**
 * Armazena as estatísticas acumuladas de um jogador.
 */
public class EstatisticaJogador {

    private int gols = 0;
    private int assistencias = 0;
    private int golsSofridos = 0;
    private int vitorias = 0;
    private int titulos = 0;
    private int vices = 0;
    private int partidasJogadas = 0;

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

    private int validarNaoNegativo(int valor, String campo) throws IllegalArgumentException{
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

    public int getVices(){return this.vices;}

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

    public void addGols(int gols) {
        this.validarNaoNegativo(gols, "Gols"); //Pode lançar @IllegalArgumentException
        this.gols += gols;
    }

    public void addAssistencias(int assistencias) {
        this.validarNaoNegativo(assistencias, "Assistências"); //Pode lançar @IllegalArgumentException
        this.assistencias += assistencias;
    }

    public void addGolsSofridos(int golsSofridos) {
        this.validarNaoNegativo(golsSofridos, "Gols Sofridos"); //Pode lançar @IllegalArgumentException
        this.golsSofridos = golsSofridos;
    }

    public void addVitorias(int vitorias) {
        this.validarNaoNegativo(vitorias, "Vitorias"); //Pode lançar @IllegalArgumentException
        this.vitorias += vitorias;
    }

    public void addTitulos(int titulos) {
        this.validarNaoNegativo(titulos, "Títulos"); //Pode lançar @IllegalArgumentException
        this.titulos += titulos;
    }

    public void addPartidasJogadas(int partidasJogadas) {
        this.validarNaoNegativo(partidasJogadas, "Partidas Jogadas"); //Pode lançar @IllegalArgumentException
        this.partidasJogadas += partidasJogadas;
    }

    public void registrarPartida(int gols, int assistencias, int golsSofridos, boolean venceu,boolean eraFinal){
        this.partidasJogadas++;
        this.addGols(gols);
        this.addAssistencias(assistencias);
        this.addGolsSofridos(golsSofridos);
        if(venceu){
            this.vitorias++;
            if(eraFinal){
                this.titulos++;
            }
        }
        else if(eraFinal) this.vices++;
    }
}

