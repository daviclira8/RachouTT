package sorteio;

import java.util.List;
import java.util.Map;
import jogador.Jogador;
import jogador.Posicao;
import jogador.Time;

public interface EstrategiaSorteio {

    List<Time> sortear(Map<Jogador, Posicao> posicoesConfirmadas, int qtdTimes);
}
