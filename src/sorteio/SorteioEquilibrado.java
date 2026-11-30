package sorteio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

import jogador.Goleiro;
import jogador.Jogador;
import jogador.Posicao;
import jogador.Time;
import racha.RachaException;

public class SorteioEquilibrado implements EstrategiaSorteio {

    @Override    
    public List<Time> sortear(Map<Jogador, Posicao> posicoesConfirmadas, int qtdTimes) {
        validarDados(posicoesConfirmadas, qtdTimes);

        List<Time> times = new ArrayList<>();
        
        for(int i = 1; i<= qtdTimes; i++){
            Time novoTime = new Time("Time " + i);
            times.add(novoTime);
        }
        return times;

        List<Jogador> jogadorLinha = new ArrayList<>();
        List<Jogador> goleiros = new ArrayList<>();

        for(Jogador j : posicoesConfirmadas.keySet()){
            Posicao posicao = posicoesConfirmadas.get(j);

            if(posicao.isLinha()){
                jogadorLinha.add(j);
            }else {
                goleiros.add(j);
            }
        }

         // Definir o critério de comparação
        Comparator<Jogador> comparador = Comparator.comparingDouble(
            (Jogador j) -> {
                Posicao posicao = posicoesConfirmadas.get(j);
                double nota = j.getNotaGeral(posicao);
                return nota;
            }
        );
        // Ordenar as listas de maneira decrescente
        goleiros.sort(comparador.reversed());
        jogadorLinha.sort(comparador.reversed());

        return times;
    }
    
    
    
    public void validarDados(Map<Jogador, Posicao> jogadores, int qtdTimes){
        if(jogadores == null){
            throw new RachaException("Não temos jogadores para realizar o sorteio");
        }
        if(jogadores.isEmpty()){
            throw new RachaException("Não temos jogadores para realizar o sorteio");
        }
        if(qtdTimes < 2){
            throw new RachaException("O racha não possui a quantidade de times suficientes");
        }
        int minimoPorTime = 2;
        int minimoNecessario = qtdTimes * minimoPorTime;
        if(jogadores.size() <  minimoNecessario){
            throw new SorteioInvalidoException(minimoNecessario, "A quantidade de jogadores não é suficiente para realizar o sorteio");
        }
    }
    
    public List<Time> sortear(Map<Jogador, Posicao> confirmados, int qtdTimes){

    }
    private void distribuirGoleiros(List<Goleiro> g, List<Time> t){

    }
    private void distribuirLinha(List<Jogador> j, List<Time> t){

    }
    
}
