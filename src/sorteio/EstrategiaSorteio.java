package sorteio;

import java.util.List;
import java.util.Map;
import jogador.Jogador;
import jogador.Posicao;
import jogador.Time;
import racha.RachaException;

public interface EstrategiaSorteio {

    List<Time> sortear(Map<Jogador, Posicao> posicoesConfirmadas, int qtdTimes);

    default List<Time> sortear(
            Map<Jogador, Posicao> posicoesConfirmadas,
            int qtdTimes,
            List<String> nomesTimes) {
        if (nomesTimes == null || nomesTimes.size() != qtdTimes) {
            throw new RachaException("Informe um nome para cada time.");
        }
        for (String nome : nomesTimes) {
            if (nome == null || nome.isBlank()) {
                throw new RachaException("Nome do time inválido.");
            }
        }

        List<Time> times = sortear(posicoesConfirmadas, qtdTimes);
        for (int i = 0; i < times.size(); i++) {
            times.get(i).setNome(nomesTimes.get(i).trim());
        }
        return times;
    }
}
