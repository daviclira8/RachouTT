package jogador;

import racha.RachaException;

public class DesempenhoJogador {

    private final Jogador jogador;
    private final int gols;
    private final int assistencias;
    private final int golsSofridos;
    private Double nota;

    public DesempenhoJogador(Jogador jogador, int gols, int assistencias) {
        this(jogador, gols, assistencias, 0);
    }

    public DesempenhoJogador(Jogador jogador, int gols, int assistencias, int golsSofridos) {
        if (jogador == null) {
            throw new RachaException("Jogador inválido.");
        }
        if (gols < 0 || assistencias < 0 || golsSofridos < 0) {
            throw new RachaException("Valores de desempenho não podem ser negativos.");
        }
        this.jogador = jogador;
        this.gols = gols;
        this.assistencias = assistencias;
        this.golsSofridos = golsSofridos;
    }

    public Jogador getJogador() {
        return jogador;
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

    public boolean temNota() {
        return nota != null;
    }

    public double getNota() {
        return nota != null ? nota : 0.0;
    }

    public void setNota(double nota) {
        Jogador.validarNota(nota);
        this.nota = nota;
    }
}
