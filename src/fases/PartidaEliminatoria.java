package fases;

import jogador.Time;
import racha.TorneioInvalidoException;

import java.util.Optional;

public class PartidaEliminatoria extends Partida {

    private int penaltisA;
    private int penaltisB;
    private boolean penaltisRegistrados;
    private boolean ehFinal;

    public PartidaEliminatoria(Time timeA, Time timeB) {
        super(timeA, timeB);
    }

    public PartidaEliminatoria(Long id, Time timeA, Time timeB) {
        super(id, timeA, timeB);
    }

    public int getPenaltisA() {
        return penaltisA;
    }

    public int getPenaltisB() {
        return penaltisB;
    }

    public boolean isPenaltisRegistrados() {
        return penaltisRegistrados;
    }

    public boolean isEhFinal() {
        return ehFinal;
    }

    public void setEhFinal(boolean ehFinal) {
        this.ehFinal = ehFinal;
    }

    public void registrarPenaltis(int a, int b) {
        if (isEncerrada()) {
            throw new TorneioInvalidoException("Não é possível registrar pênaltis em partida encerrada.");
        }
        if (getGolsA() != getGolsB()) {
            throw new TorneioInvalidoException("Pênaltis só podem ser registrados em caso de empate.");
        }
        if (a < 0 || b < 0 || a == b) {
            throw new TorneioInvalidoException("Placar de pênaltis inválido.");
        }
        this.penaltisA = a;
        this.penaltisB = b;
        this.penaltisRegistrados = true;
    }

    @Override
    public void encerrar() {
        if (getGolsA() == getGolsB() && !penaltisRegistrados) {
            throw new TorneioInvalidoException("Partida eliminatória empatada precisa de decisão por pênaltis.");
        }
        super.encerrar(ehFinal);
    }

    @Override
    public Optional<Time> getVencedor() {
        if (!isEncerrada()) {
            return Optional.empty();
        }
        if (getGolsA() != getGolsB()) {
            return super.getVencedor();
        }
        if (!penaltisRegistrados) {
            return Optional.empty();
        }
        return Optional.of(penaltisA > penaltisB ? getTimeA() : getTimeB());
    }
}
