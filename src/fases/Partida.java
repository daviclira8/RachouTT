package fases;

import jogador.DesempenhoJogador;
import jogador.Jogador;
import jogador.Posicao;
import jogador.Time;
import racha.TorneioInvalidoException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class Partida {

    private static final AtomicLong PROXIMO_ID = new AtomicLong(1);

    private final Long id;
    private final Time timeA;
    private final Time timeB;
    private int golsA;
    private int golsB;
    private boolean encerrada;
    private final List<DesempenhoJogador> desempenhos = new ArrayList<>();

    public Partida(Time timeA, Time timeB) {
        this(PROXIMO_ID.getAndIncrement(), timeA, timeB);
    }

    public Partida(Long id, Time timeA, Time timeB) {
        if (id == null || id <= 0) {
            throw new TorneioInvalidoException("ID da partida inválido.");
        }
        if (timeA == null || timeB == null) {
            throw new TorneioInvalidoException("Os times da partida devem ser informados.");
        }
        if (timeA.equals(timeB)) {
            throw new TorneioInvalidoException("Os times da partida devem ser diferentes.");
        }
        this.id = id;
        this.timeA = timeA;
        this.timeB = timeB;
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

    public boolean isEncerrada() {
        return encerrada;
    }

    public List<DesempenhoJogador> getDesempenhos() {
        return List.copyOf(desempenhos);
    }

    public void registrarResultado(int golsA, int golsB) {
        if (encerrada) {
            throw new TorneioInvalidoException("Não é possível alterar uma partida encerrada.");
        }
        if (golsA < 0 || golsB < 0) {
            throw new TorneioInvalidoException("Quantidade de gols não pode ser negativa.");
        }
        this.golsA = golsA;
        this.golsB = golsB;
    }

    public void registrarDesempenho(DesempenhoJogador desempenho) {
        if (encerrada) {
            throw new TorneioInvalidoException("Não é possível registrar desempenho em partida encerrada.");
        }
        if (desempenho == null) {
            throw new TorneioInvalidoException("Desempenho inválido.");
        }
        Jogador jogador = desempenho.getJogador();
        boolean pertence = timeA.getJogadores().contains(jogador) || timeB.getJogadores().contains(jogador);
        if (!pertence) {
            throw new TorneioInvalidoException("Jogador não pertence a nenhum dos times da partida.");
        }
        boolean jaRegistrado = desempenhos.stream()
                .anyMatch(d -> d.getJogador().equals(jogador));
        if (jaRegistrado) {
            throw new TorneioInvalidoException("Desempenho do jogador já registrado nesta partida.");
        }
        desempenhos.add(desempenho);
    }

    public Optional<Time> getVencedor() {
        if (!encerrada || golsA == golsB) {
            return Optional.empty();
        }
        return Optional.of(golsA > golsB ? timeA : timeB);
    }

    public void encerrar() {
        encerrar(false);
    }

    protected void encerrar(boolean eraFinal) {
        if (encerrada) {
            throw new TorneioInvalidoException("A partida já está encerrada.");
        }
        this.encerrada = true;
        atualizarEstatisticas(eraFinal);
    }

    private void atualizarEstatisticas(boolean eraFinal) {
        Optional<Time> vencedor = getVencedor();
        atualizarEstatisticasDoTime(timeA, golsB, vencedor.isPresent() && vencedor.get().equals(timeA), eraFinal);
        atualizarEstatisticasDoTime(timeB, golsA, vencedor.isPresent() && vencedor.get().equals(timeB), eraFinal);
    }

    private void atualizarEstatisticasDoTime(Time time, int golsSofridosTime, boolean venceu, boolean eraFinal) {
        Map<Jogador, Posicao> posicoesTime = time.getPosicoes();
        for (Jogador j : time.getJogadores()) {
            DesempenhoJogador desempenho = buscarDesempenho(j);
            int gols = desempenho != null ? desempenho.getGols() : 0;
            int assistencias = desempenho != null ? desempenho.getAssistencias() : 0;
            Posicao posicao = posicoesTime.getOrDefault(j, j.getPosicao());
            int golsSofridos = !posicao.isLinha()
                    ? (desempenho != null && desempenho.getGolsSofridos() > 0 ? desempenho.getGolsSofridos() : golsSofridosTime)
                    : 0;

            j.getEstatisticas().registrarPartida(gols, assistencias, golsSofridos, venceu, eraFinal);

            if (desempenho != null && desempenho.temNota()) {
                j.addNota(desempenho.getNota());
            }
        }
    }

    private DesempenhoJogador buscarDesempenho(Jogador jogador) {
        for (DesempenhoJogador d : desempenhos) {
            if (d.getJogador().equals(jogador)) {
                return d;
            }
        }
        return null;
    }
}
