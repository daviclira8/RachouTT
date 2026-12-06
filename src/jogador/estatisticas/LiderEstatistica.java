package jogador.estatisticas;

import jogador.Jogador;
import jogador.JogadoresCadastrados;

import java.util.List;
import java.util.Optional;

public class LiderEstatistica {
    private final TipoEstatistica tipoEstatistica;
    private final List<Jogador> jogadores;

    public LiderEstatistica(TipoEstatistica tipo, JogadoresCadastrados jogadoresCadastrados) {
        this.tipoEstatistica = tipo;
        this.jogadores = jogadoresCadastrados.listarJogadores().stream()
                .sorted(tipo.comparador())
                .toList();
    }

    public TipoEstatistica getTipoEstatistica() {
        return tipoEstatistica;
    }

    public List<Jogador> getRanking() {
        return jogadores;
    }

    public Optional<Jogador> getLider() {
        return jogadores.stream().findFirst();
    }

    public double valorDe(Jogador jogador) {
        return tipoEstatistica.valorDe(jogador);
    }
}
