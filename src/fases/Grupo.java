package fases;

import jogador.Time;
import jogador.estatisticas.LinhaClassificação;
import racha.TorneioInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Grupo {

    private final String nome;
    private final List<Time> times;
    private final List<Partida> partidas;

    public Grupo(String nome, List<Time> times) {
        if (nome == null || nome.isBlank()) {
            throw new TorneioInvalidoException("Nome do grupo inválido.");
        }
        if (times == null || times.size() < 2) {
            throw new TorneioInvalidoException("O grupo precisa de pelo menos 2 times.");
        }
        this.nome = nome;
        this.times = List.copyOf(times);
        this.partidas = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public List<Time> getTimes() {
        return times;
    }

    public List<Partida> getPartidas() {
        return List.copyOf(partidas);
    }

    public void gerarPartidas() {
        if (!partidas.isEmpty()) {
            throw new TorneioInvalidoException("As partidas do grupo já foram geradas.");
        }
        for (int i = 0; i < times.size(); i++) {
            for (int j = i + 1; j < times.size(); j++) {
                partidas.add(new Partida(times.get(i), times.get(j)));
            }
        }
    }

    public boolean isConcluida() {
        return !partidas.isEmpty() && partidas.stream().allMatch(Partida::isEncerrada);
    }

    public List<LinhaClassificação> calcularClassificacao() {
        Map<Time, LinhaClassificação> tabela = new HashMap<>();
        for (Time t : times) {
            tabela.put(t, new LinhaClassificação(t));
        }

        for (Partida p : partidas) {
            if (!p.isEncerrada()) {
                continue;
            }
            LinhaClassificação linhaA = tabela.get(p.getTimeA());
            LinhaClassificação linhaB = tabela.get(p.getTimeB());
            if (linhaA != null && linhaB != null) {
                linhaA.registrarJogo(p.getGolsA(), p.getGolsB());
                linhaB.registrarJogo(p.getGolsB(), p.getGolsA());
            }
        }

        List<LinhaClassificação> classificacao = new ArrayList<>(tabela.values());
        Collections.sort(classificacao);
        return List.copyOf(classificacao);
    }
}
