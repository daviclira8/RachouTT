package fases;


import jogador.Time;
import java.util.List;

public class Grupo {

    private final List<Time> times;
    private final byte id;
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

    public byte getId() {
        return id;
    }
}
