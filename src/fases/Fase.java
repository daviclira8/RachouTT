package fases;
import jogador.Time;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
abstract class Fase implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Partida> partidas = new ArrayList<>();

    public abstract void gerarPartidas();

    public abstract List<Time>  getClassificados();

    protected void addPartida(Partida partida) {
        partidas.add(partida);
    }

    public boolean isConcluida(){
        return !partidas.isEmpty() && partidas.stream().allMatch(Partida::isEncerrada);
    }

    public List<Partida> getPartidas() {
        return List.copyOf(partidas);
    }
}
