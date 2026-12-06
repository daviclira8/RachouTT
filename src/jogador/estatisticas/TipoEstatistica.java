package jogador.estatisticas;

import jogador.Jogador;

import java.util.Comparator;
import java.util.function.ToDoubleFunction;

public enum TipoEstatistica {
    Titulo(j -> j.getEstatisticas().getTitulos(), true),
    Vices(j -> j.getEstatisticas().getVices(), true),
    GolsMarcados(j -> j.getEstatisticas().getGols(), true),
    Assistencias(j -> j.getEstatisticas().getAssistencias(), true),
    MenosGolsSofridos(j -> j.getEstatisticas().getGolsSofridos(), false),
    MaiorNotaGeral(j -> (int)j.getNotaGeral(j.getPosicao()), true);

    private final ToDoubleFunction<Jogador> leitorDeValor;
    private final boolean maiorEhMelhor;

    TipoEstatistica(ToDoubleFunction<Jogador> extrator, boolean maiorEhMelhor) {
        this.leitorDeValor = extrator;
        this.maiorEhMelhor = maiorEhMelhor;
    }

    public double valorDe(Jogador jogador) {
        return leitorDeValor.applyAsDouble(jogador);
    }

    public Comparator<Jogador> comparador() {
        Comparator<Jogador> crescente = Comparator.comparingDouble(leitorDeValor);
        return maiorEhMelhor ? crescente.reversed() : crescente;
    }
}
