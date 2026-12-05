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
    public List<Jogador> getGoleiros(){
        List<Jogador> goleiros = new ArrayList<>();

        for(Jogador j : jogadores){
            Posicao posicao = posicoes.get(j);
            if(!posicao.isLinha()){
                goleiros.add(j);
            }
        }
        return goleiros;
    }
    public double getSomaNotas(){
        double soma = 0.0;
        for(Jogador j : jogadores){
            Posicao posicao = posicoes.get(j);
           
            soma += j.getNotaGeral(posicao); 
        }
        return soma;
    }

    public String getNome() {
        return nome;
    }

    public List<Jogador> getJogadores() {
        return List.copyOf(jogadores);
    }

    public Map<Jogador, Posicao> getPosicoes() {
        return Map.copyOf(posicoes);
    }

    public Escalacao sugerirEscalacao() {

        Jogador goleiro = null;
        List<Jogador> linha = new ArrayList<>();

        double maiorNota = -1.0;

        for (Jogador j : jogadores) {

            Posicao posicao = posicoes.get(j);

            if (!posicao.isLinha()) {
                double nota = j.getNotaGeral(posicao);
                if (nota > maiorNota) {
                    if (goleiro != null) {
                        linha.add(goleiro);
                    }
                    goleiro = j;
                    maiorNota = nota;
                } else {
                    linha.add(j);
                }
            } else {
                linha.add(j);
            }
        }
        return new Escalacao(goleiro, linha, posicoes);
    }


}
