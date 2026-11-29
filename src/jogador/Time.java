package jogador;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import racha.RachaException;

import java.util.ArrayList;
public class Time {
    private final String nome;
    private final List<Jogador> jogadores;
    private final Map<Jogador, Posicao> posicoes;
    public Time(String nome){
        validarDados(nome);
        this.nome = nome;
        this.jogadores = new ArrayList<>();
        this.posicoes = new HashMap<>();
    }

    public void validarDados(String nome){
        if(nome == null || nome.isBlank()){
            throw new RachaException("Nome do time inválido");
        }
    }

    public void adicionarJogador(Jogador j, Posicao posicao){
        if(j == null){
            throw new RachaException("Jogador nulo.");
        }
        if(posicao == null){
            throw new RachaException("Posição Nula.");
        }
        if(jogadores.contains(j)){
            throw new RachaException("O jogador já pertence ao time.");
        }
        jogadores.add(j);
        posicoes.put(j, posicao);

    }
}
