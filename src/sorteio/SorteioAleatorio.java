package sorteio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jogador.Jogador;
import jogador.Posicao;
import jogador.Time;
import racha.RachaException;

public class SorteioAleatorio implements EstrategiaSorteio {

    private final Random random;  


    public SorteioAleatorio(){
        this.random = new Random();
    }

    @Override
    public List<Time> sortear(Map<Jogador, Posicao> posicoesConfirmadas, int qtdTimes) {
        List<Time> times = new ArrayList<>();
        validarDados(posicoesConfirmadas, qtdTimes);

        for (int i = 1; i <= qtdTimes; i++) {
            times.add(new Time("Time " + i));
        }
        
        List<Jogador> jogadorLinha = new ArrayList<>();
        List<Jogador> goleiros = new ArrayList<>();
        
        for(Jogador j : posicoesConfirmadas.keySet()){
            if(j.getPosicao().isLinha()){
                jogadorLinha.add(j);
            } else{
                goleiros.add(j);
            }
        }

        // Embaralhar as listas de jogadores.
        Collections.shuffle(goleiros, random);
        Collections.shuffle(jogadorLinha, random);

        // Embaralhar os times para evitar preferência
        // pelos primeiros times da lista.
        Collections.shuffle(times, random);

        // Distribuir os goleiros ciclicamente.
        for (int i = 0; i < goleiros.size(); i++) {

            Jogador j = goleiros.get(i);
            Posicao posicao = posicoesConfirmadas.get(j);

            int indiceTime = i % qtdTimes;

            Time escolhido = times.get(indiceTime);

            escolhido.adicionarJogador(j, posicao);
        }

        // Continuar a distribuição a partir do índice
        // seguinte ao último goleiro distribuído.
        for (int i = 0; i < jogadorLinha.size(); i++) {

            Jogador j = jogadorLinha.get(i);
            Posicao posicao = posicoesConfirmadas.get(j);

            int indiceTime = (goleiros.size() + i) % qtdTimes;

            Time escolhido = times.get(indiceTime);

            escolhido.adicionarJogador(j, posicao);
        }

        
        
        
        return times;
    }

    private void validarDados(Map<Jogador, Posicao> jogadores, int qtdTimes){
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

    
}
