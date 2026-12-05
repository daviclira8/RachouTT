package jogador.estatisticas;

import jogador.Time;
import racha.RachaException;

public class LinhaClassificação implements Comparable<LinhaClassificação> {

    private final Time time;
    private int pontos;
    private int vitorias;
    private int empates;
    private int derrotas;
    private int golsPro;
    private int golsContra;

    public LinhaClassificação(Time time) {
        if (time == null) {
            throw new RachaException("Time inválido para classificação.");
        }
        this.time = time;
    }

    public void registrarJogo(int golsFeitos, int golsSofridos) {
        if (golsFeitos < 0 || golsSofridos < 0) {
            throw new RachaException("Gols não podem ser negativos.");
        }
        this.golsPro += golsFeitos;
        this.golsContra += golsSofridos;
        if (golsFeitos > golsSofridos) {
            this.vitorias++;
            this.pontos += 3;
        } else if (golsFeitos == golsSofridos) {
            this.empates++;
            this.pontos += 1;
        } else {
            this.derrotas++;
        }
    }

    public Time getTime() {
        return time;
    }

    public int getPontos() {
        return pontos;
    }

    public int getVitorias() {
        return vitorias;
    }

    public int getEmpates() {
        return empates;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public int getGolsPro() {
        return golsPro;
    }

    public int getGolsContra() {
        return golsContra;
    }

    public int getSaldo() {
        return golsPro - golsContra;
    }

    @Override
    public int compareTo(LinhaClassificação outra) {
        int cmp = Integer.compare(outra.pontos, this.pontos);
        if (cmp != 0) return cmp;
        cmp = Integer.compare(outra.vitorias, this.vitorias);
        if (cmp != 0) return cmp;
        cmp = Integer.compare(outra.getSaldo(), this.getSaldo());
        if (cmp != 0) return cmp;
        cmp = Integer.compare(outra.golsPro, this.golsPro);
        if (cmp != 0) return cmp;
        return this.time.getNome().compareToIgnoreCase(outra.time.getNome());
    }
}
