package fases;

import jogador.CadastroInvalidoException;
import jogador.Jogador;
import jogador.Time;
import racha.TorneioInvalidoException;

import java.util.Optional;

public class Partida {

    private static long contadorID = 1;
    private final Long id;
    private Time timeA;
    private Time timeB;
    private int golsA;
    private int golsB;
    private boolean encerrada = false;
    private boolean ehFinal;


    public Partida(Time timeA, Time timeB, boolean ehFinal) throws IllegalArgumentException{
        this.id = this.contadorID;
        this.contadorID++;

        if(timeA == null || timeB == null){
            throw new IllegalArgumentException("Times inseridos Inválidos");
        }
        if (timeA.equals(timeB)) {
            throw new IllegalArgumentException("Os times da partida devem ser diferentes.");
        }

        this.timeA = timeA;
        this.timeB = timeB;
        this.ehFinal = ehFinal;
    }

    public Long getId() {
        return id;
    }

    public Time getTimeA() {
        return timeA;
    }

    public Time getTimeB() {
        return timeB;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public boolean isFinal() {
        return ehFinal;
    }

    public Optional<Time> getVencedor() {
        if (!encerrada || golsA == golsB) {
            return Optional.empty();
        }
        return Optional.of(golsA > golsB ? timeA : timeB);
    }

    public void registrarDesempenhoPartidaJogador(Jogador jogador, int gols, int assistencias, int golsSofridos, Time time)
            throws CadastroInvalidoException, IllegalArgumentException, TorneioInvalidoException{
        if(jogador == null) throw new CadastroInvalidoException("Jogador");

        if (encerrada) throw new TorneioInvalidoException("Não é possível registrar desempenho em partida encerrada");

        if(gols < 0 || assistencias < 0 || golsSofridos < 0) throw new IllegalArgumentException("Estatísticas inseridas negativas");

        boolean pertence = timeA.getJogadores().contains(jogador) || timeB.getJogadores().contains(jogador);
        if (!pertence) {
            throw new TorneioInvalidoException("Jogador não pertence a nenhum dos times da partida");
        }

        //Cabe à classe de interface perceber se o desempenho do jogador for instanciado mais de uma vez para a mesma partida
        //recomendo uma grande lista com o nome de todos os jogadores do jogo odne o usuario digita as estatisticas de cada com com base no seu nome
        //dessa maneira fica mais fácil essa verificação

        boolean venceu;
        if (time.equals(this.timeA)) {
            venceu = golsA > golsB;
        } else if (time.equals(this.timeB)) {
            venceu = golsB > golsA;
        } else {
            venceu = false;
            throw new TorneioInvalidoException("Time não participa da partida.");
        }

        jogador.getEstatisticas().registrarPartida(jogador, gols, assistencias, golsSofridos, venceu, this.ehFinal);
    }

    public void registrarResultado(int golsA, int golsB) throws CadastroInvalidoException, TorneioInvalidoException{
        if (encerrada) {
            throw new TorneioInvalidoException("Não é possível alterar uma partida encerrada");
        }
        if (golsA < 0 || golsB < 0) {
            throw new CadastroInvalidoException("Gols");
        }
        this.golsA = golsA;
        this.golsB = golsB;
        this.encerrada = true;
        //note que o desempenho de todos os jogadores da partida deve ser instanciado antes de registrar o resultado da partida.
    }

}
