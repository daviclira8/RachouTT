package fases;


import jogador.Time;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Grupo implements Serializable {
    private static final long serialVersionUID = 1L;


    private final List<Time> times;
    private final byte id;
    private final List<Partida> partidas = new ArrayList<>();
    //id é para diferenciar os grupos mais facilmente, o ideal é diferenciar com numeros inteiros pequenos(ex: 1, 2, 3,...)

    public Grupo(List<Time> times, byte id)throws IllegalArgumentException{
        if(times == null || times.isEmpty()) throw new IllegalArgumentException("Times não informados");

        if (id < 1 || id > 12) throw new IllegalArgumentException("Id do grupo deve estar entre 1 e 12");

        this.times = times;
        this.id = id;
    }

    public List<Time> getTimes() {
        return times;
    }

    public List<Partida> getPartidas() {
        return List.copyOf(partidas);
    }

    public byte getId() {
        return id;
    }

    public void addPartidas(Partida partida) throws IllegalArgumentException{
        if(partida == null) throw new IllegalArgumentException("Alguma partida deve ser instanciada");

        this.partidas.add(partida);
    }
}
