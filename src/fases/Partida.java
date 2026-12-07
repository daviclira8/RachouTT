package fases;

import jogador.CadastroInvalidoException;
import jogador.Jogador;
import jogador.Time;
import racha.GolsSofridosIncompativeisException;
import racha.TorneioInvalidoException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.LinkedHashMap;
import java.util.Map;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;

    private static long contadorID = 1;
    private final Long id;
    private Time timeA;
    private Time timeB;
    private int golsA;
    private int golsB;
    private boolean encerrada = false;
    private boolean ehFinal;
    private boolean ehMataMata;
    private Time vencedorPenaltis;
    private final Map<Jogador, DesempenhoJogador> desempenhos = new LinkedHashMap<>();

    private static class DesempenhoJogador implements Serializable {
        private static final long serialVersionUID = 1L;

        private final int gols;
        private final int assistencias;
        private final int golsSofridos;
        private final Time time;

        private DesempenhoJogador(int gols, int assistencias, int golsSofridos, Time time) {
            this.gols = gols;
            this.assistencias = assistencias;
            this.golsSofridos = golsSofridos;
            this.time = time;
        }
    }

    public static void reiniciarContadorID() {
        contadorID = 1;
    }

    public Partida(Time timeA, Time timeB, boolean ehFinal) throws IllegalArgumentException{
        this(timeA, timeB, ehFinal, false);
    }

    public Partida(Time timeA, Time timeB, boolean ehFinal, boolean ehMataMata)
            throws IllegalArgumentException {
        this.id = Partida.contadorID;
        Partida.contadorID++;

        if(timeA == null || timeB == null){
            throw new IllegalArgumentException("Times inseridos Inválidos");
        }
        if (timeA.equals(timeB)) {
            throw new IllegalArgumentException("Os times da partida devem ser diferentes.");
        }

        this.timeA = timeA;
        this.timeB = timeB;
        this.ehFinal = ehFinal;
        this.ehMataMata = ehMataMata;
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        contadorID = Math.max(contadorID, id + 1);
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

    public int getGolsA() {
        return golsA;
    }

    public int getGolsB() {
        return golsB;
    }

    public OptionalInt getGolsDoJogador(Jogador jogador) {
        DesempenhoJogador desempenho = desempenhos.get(jogador);
        return desempenho == null ? OptionalInt.empty() : OptionalInt.of(desempenho.gols);
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public boolean isFinal() {
        return ehFinal;
    }

    public boolean isMataMata() {
        return ehMataMata;
    }

    void marcarComoMataMata() {
        ehMataMata = true;
    }

    public Optional<Time> getVencedorPenaltis() {
        return Optional.ofNullable(vencedorPenaltis);
    }

    public Optional<Time> getVencedor() {
        if (!encerrada) {
            return Optional.empty();
        }
        if (golsA == golsB) {
            return getVencedorPenaltis();
        }
        return Optional.of(golsA > golsB ? timeA : timeB);
    }

    public void registrarDesempenhoPartidaJogador(Jogador jogador, int gols, int assistencias, int golsSofridos, Time time)
            throws CadastroInvalidoException, IllegalArgumentException, TorneioInvalidoException{
        validarDesempenho(jogador, gols, assistencias, golsSofridos, time);

        if (desempenhos.containsKey(jogador)) {
            throw new TorneioInvalidoException("O desempenho deste jogador já foi registrado.");
        }

        desempenhos.put(jogador, new DesempenhoJogador(gols, assistencias, golsSofridos, time));
    }

    public void corrigirDesempenhoPartidaJogador(Jogador jogador, int gols, int assistencias,
                                                  int golsSofridos, Time time)
            throws CadastroInvalidoException, IllegalArgumentException, TorneioInvalidoException {
        validarDesempenho(jogador, gols, assistencias, golsSofridos, time);

        if (!desempenhos.containsKey(jogador)) {
            throw new TorneioInvalidoException("O desempenho deste jogador ainda não foi registrado.");
        }

        desempenhos.put(jogador, new DesempenhoJogador(gols, assistencias, golsSofridos, time));
    }

    private void validarDesempenho(Jogador jogador, int gols, int assistencias, int golsSofridos, Time time) {
        if(jogador == null) throw new CadastroInvalidoException("Jogador");

        if (encerrada) throw new TorneioInvalidoException("Não é possível registrar desempenho em partida encerrada");

        if(gols < 0 || assistencias < 0 || golsSofridos < 0) throw new IllegalArgumentException("Estatísticas inseridas negativas");

        if (time == null || (!time.equals(timeA) && !time.equals(timeB))) {
            throw new TorneioInvalidoException("Time não participa da partida.");
        }
        if (!time.getJogadores().contains(jogador)) {
            throw new TorneioInvalidoException("Jogador não pertence ao time informado.");
        }
    }

    public void registrarResultado(int golsA, int golsB) throws CadastroInvalidoException, TorneioInvalidoException{
        registrarResultado(golsA, golsB, null);
    }

    public void registrarResultado(int golsA, int golsB, Time vencedorPenaltis)
            throws CadastroInvalidoException, TorneioInvalidoException {
        if (encerrada) {
            throw new TorneioInvalidoException("Não é possível alterar uma partida encerrada");
        }
        if (golsA < 0 || golsB < 0) {
            throw new CadastroInvalidoException("Gols");
        }

        int jogadoresNaPartida = timeA.getJogadores().size() + timeB.getJogadores().size();
        if (desempenhos.size() != jogadoresNaPartida) {
            throw new TorneioInvalidoException("Registre o desempenho de todos os jogadores antes do resultado.");
        }

        validarGolsSofridos(golsA, golsB);
        if (golsA == golsB && ehMataMata) {
            if (vencedorPenaltis == null
                    || (!vencedorPenaltis.equals(timeA) && !vencedorPenaltis.equals(timeB))) {
                throw new TorneioInvalidoException(
                        "Informe qual time venceu nos pênaltis para encerrar o mata-mata."
                );
            }
        } else if (vencedorPenaltis != null) {
            throw new TorneioInvalidoException(
                    "O vencedor nos pênaltis só pode ser informado em um empate do mata-mata."
            );
        }

        this.golsA = golsA;
        this.golsB = golsB;
        this.vencedorPenaltis = vencedorPenaltis;
        timeA.registrarJogo(golsA, golsB);
        timeB.registrarJogo(golsB, golsA);

        for (Map.Entry<Jogador, DesempenhoJogador> entrada : desempenhos.entrySet()) {
            DesempenhoJogador desempenho = entrada.getValue();
            boolean venceu = desempenho.time.equals(timeA)
                    ? golsA > golsB || (vencedorPenaltis != null && vencedorPenaltis.equals(timeA))
                    : golsB > golsA || (vencedorPenaltis != null && vencedorPenaltis.equals(timeB));
            entrada.getKey().getEstatisticas().registrarPartida(
                    entrada.getKey(),
                    desempenho.gols,
                    desempenho.assistencias,
                    desempenho.golsSofridos,
                    venceu,
                    ehFinal);
        }

        this.encerrada = true;
    }

    private void validarGolsSofridos(long golsA, long golsB) {
        long golsSofridosA = 0;
        long golsSofridosB = 0;
        for (DesempenhoJogador desempenho : desempenhos.values()) {
            if (desempenho.time.equals(timeA)) {
                golsSofridosA += desempenho.golsSofridos;
            } else {
                golsSofridosB += desempenho.golsSofridos;
            }
        }

        if (golsSofridosA != golsB) {
            throw new GolsSofridosIncompativeisException(
                    "A soma dos gols sofridos por " + timeA.getNome() + " (" + golsSofridosA
                            + ") deve corresponder aos gols marcados por " + timeB.getNome()
                            + " (" + golsB + "). Corrija os desempenhos antes de encerrar a partida."
            );
        }
        if (golsSofridosB != golsA) {
            throw new GolsSofridosIncompativeisException(
                    "A soma dos gols sofridos por " + timeB.getNome() + " (" + golsSofridosB
                            + ") deve corresponder aos gols marcados por " + timeA.getNome()
                            + " (" + golsA + "). Corrija os desempenhos antes de encerrar a partida."
            );
        }
    }

}
