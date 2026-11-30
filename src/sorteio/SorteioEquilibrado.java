package sorteio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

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

         // Definir o critério de comparação, permite escolher qual critério de avaliação usar para comparar os jogadores, no caso, as notas.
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

        distribuirGoleiros(goleiros, times, posicoesConfirmadas);
        distribuirLinha(jogadorLinha, times, posicoesConfirmadas);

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
    
   
    private void distribuirGoleiros(List<Jogador> goleiros, List<Time> times, Map<Jogador, Posicao> posicoesConfirmadas) {

        for (Jogador j : goleiros) { //Percorre os goleiros em ordem crescente de nota.

            Time escolhido = times.get(0); // Usa o primeiro time como referencia.

            for (Time t : times) { // Analisa os times para encontrar o mais adequado.

                int qtdGoleirosAtual = t.getGoleiros().size(); // Quantidade de goleiros.

                int qtdGoleirosEscolhido = escolhido.getGoleiros().size(); // Verifica quantos goleiros um time tem. 

                if (qtdGoleirosAtual < qtdGoleirosEscolhido) { // O goleiro vai primeiro para o time que não tem goleiros.

                    escolhido = t;

                } else if (qtdGoleirosAtual == qtdGoleirosEscolhido) { // Em caso de empate, prioriza o time com menor soma de notas.

                    if (t.getSomaNotas() < escolhido.getSomaNotas()) {
                    escolhido = t;
                    }
                }
            }
            Posicao posicao = posicoesConfirmadas.get(j); // Recupera a posição confirmada no racha.

            escolhido.adicionarJogador(j, posicao); // Adiciona o goleiro, ápos todas as verificações.
        }
    }

    private void distribuirLinha(List<Jogador> jogadorLinha, List<Time> times, Map<Jogador, Posicao> posicoesConfirmadas) {

        for (Jogador j : jogadorLinha) { // Percorre os jogadores em ordem crecente de nota.

            Time escolhido = times.get(0); // COmeça do primeiro time.

            for (Time t : times) { // Procura o time mais adequado para receber o jogador.

                int qtdJogadoresAtual = t.getJogadores().size(); // Verifica a quantidade de jogadores do time. 

                int qtdJogadoresEscolhido = escolhido.getJogadores().size();    

                if (qtdJogadoresAtual < qtdJogadoresEscolhido) { //Prioriza o time com menos integrantes.
                    escolhido = t;
                } else if (qtdJogadoresAtual == qtdJogadoresEscolhido) {
                    if (t.getSomaNotas() < escolhido.getSomaNotas()) { // Escolhe o time com a menor soma de notas.
                    escolhido = t;
                    }
                }
            }
        
        Posicao posicao = posicoesConfirmadas.get(j);

        escolhido.adicionarJogador(j, posicao);
        }
    }
}
