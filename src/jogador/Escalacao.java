package jogador;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class Escalacao {

    private final Jogador goleiro;
    private final List<Jogador> linha;
    private final Map<Jogador, Posicao> posicoes;

    public Escalacao(Jogador goleiro, List<Jogador> linha,
                     Map<Jogador, Posicao> posicoes) {

        this.goleiro = goleiro;
        this.linha = List.copyOf(linha);
        this.posicoes = Map.copyOf(posicoes);
    }

    public Jogador getGoleiro() {
        return goleiro;
    }

    public List<Jogador> getLinha() {
        return linha;
    }

    public List<Jogador> getLinhaPorPosicao(Posicao posicao) {

        List<Jogador> resultado = new ArrayList<>();

        for (Jogador j : linha) {
            if (posicoes.get(j) == posicao) {
                resultado.add(j);
            }
        }

        return resultado;
    }
}