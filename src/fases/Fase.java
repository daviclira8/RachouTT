package fases;

import jogador.Time;

import java.util.ArrayList;
import java.util.List;

public abstract class Fase {

    protected final List<Partida> partidas = new ArrayList<>();

    public abstract void gerarPartidas();

    public abstract List<Time> getClassificados();

    public boolean isConcluida() {
        return !partidas.isEmpty() && partidas.stream().allMatch(Partida::isEncerrada);
    }

    public List<Partida> getPartidas() {
        return List.copyOf(partidas);
    }
}
//