package fases;

import jogador.Time;
import jogador.estatisticas.LinhaClassificação;
import racha.TorneioInvalidoException;

import java.util.ArrayList;
import java.util.List;

public class FaseDeGrupos extends Fase {

    private final List<Grupo> grupos = new ArrayList<>();
    private final int classificadosPorGrupo;

    public FaseDeGrupos(List<Time> times, int timesPorGrupo, int classificadosPorGrupo) {
        if (times == null || times.size() < 2) {
            throw new TorneioInvalidoException("Quantidade insuficiente de times para a fase de grupos.");
        }
        if (timesPorGrupo < 2 || timesPorGrupo > times.size()) {
            throw new TorneioInvalidoException("Quantidade de times por grupo inválida.");
        }
        if (classificadosPorGrupo < 1 || classificadosPorGrupo > timesPorGrupo) {
            throw new TorneioInvalidoException("Quantidade de classificados por grupo inválida.");
        }
        this.classificadosPorGrupo = classificadosPorGrupo;
        criarGrupos(times, timesPorGrupo);
    }

    private void criarGrupos(List<Time> times, int timesPorGrupo) {
        int indice = 0;
        char letra = 'A';
        while (indice < times.size()) {
            int fim = Math.min(indice + timesPorGrupo, times.size());
            // Evita grupo com apenas 1 time quando sobra 1 no final.
            if (times.size() - fim == 1) {
                fim = times.size();
            }
            List<Time> sublista = times.subList(indice, fim);
            grupos.add(new Grupo("Grupo " + letra, sublista));
            letra++;
            indice = fim;
        }
    }

    public List<Grupo> getGrupos() {
        return List.copyOf(grupos);
    }

    public int getClassificadosPorGrupo() {
        return classificadosPorGrupo;
    }

    @Override
    public void gerarPartidas() {
        if (!partidas.isEmpty()) {
            throw new TorneioInvalidoException("As partidas da fase de grupos já foram geradas.");
        }
        for (Grupo grupo : grupos) {
            grupo.gerarPartidas();
            partidas.addAll(grupo.getPartidas());
        }
    }

    @Override
    public List<Time> getClassificados() {
        if (!isConcluida()) {
            throw new TorneioInvalidoException("A fase de grupos ainda não foi concluída.");
        }
        List<Time> classificados = new ArrayList<>();
        for (Grupo grupo : grupos) {
            List<LinhaClassificação> tabela = grupo.calcularClassificacao();
            int limite = Math.min(classificadosPorGrupo, tabela.size());
            for (int i = 0; i < limite; i++) {
                classificados.add(tabela.get(i).getTime());
            }
        }
        return List.copyOf(classificados);
    }
}
