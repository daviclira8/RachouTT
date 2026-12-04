package jogador.estatisticas;

import jogador.Jogador;

import java.util.Comparator;
import java.util.function.ToIntFunction;

public enum TipoEstatistica {
    Titulo(j -> j.getEstatisticas().getTitulos(), true),
    Vices(j -> j.getEstatisticas().getVices(), true),
    GolsMarcados(j -> j.getEstatisticas().getGols(), true),
    Assistencias(j -> j.getEstatisticas().getAssistencias(), true),
    MenosGolsSofridos(j -> j.getEstatisticas().getGolsSofridos(), false),
    MaiorNotaGeral(j -> (int)j.getNotaGeral(j.getPosicao()), true);

    private final ToIntFunction<Jogador> extrator;
    private final boolean maiorEhMelhor;

    TipoEstatistica(ToIntFunction<Jogador> extrator, boolean maiorEhMelhor) {
        this.extrator = extrator;
        this.maiorEhMelhor = maiorEhMelhor;
    }

    public int valorDe(Jogador jogador) {
        return extrator.applyAsInt(jogador);
    }

    public Comparator<Jogador> comparador() {
        Comparator<Jogador> crescente = Comparator.comparingInt(extrator);
        return maiorEhMelhor ? crescente.reversed() : crescente;
    }
}
