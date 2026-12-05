package fases;

import jogador.Time;
import racha.TorneioInvalidoException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FaseDeGrupos extends Fase{

    private List<Grupo> grupos;
    private int classificadosPorGrupo;
    public boolean turnoEReturno;

    public FaseDeGrupos(List<Time> times, int timesPorGrupo, int classificadosPorGrupo, boolean turnoEReturno){

        if (times == null || times.isEmpty()) throw new IllegalArgumentException("Times não informados");
        if (timesPorGrupo <= 0 || classificadosPorGrupo <= 0) throw new IllegalArgumentException("Valores devem ser positivos");
        if (classificadosPorGrupo > timesPorGrupo) throw new IllegalArgumentException("Classificados não pode exceder times por grupo");
        if (times.size() % timesPorGrupo != 0) throw new IllegalArgumentException("Quantidade de times não divide igualmente pelos grupos");

        this.classificadosPorGrupo = classificadosPorGrupo;
        this.turnoEReturno = turnoEReturno;

        this.gerarGrupos(times, timesPorGrupo);
    }

    private void gerarGrupos(List<Time> times, int timesPorGrupo) throws IllegalArgumentException {
        int qtdGrupos = times.size() / timesPorGrupo;
        if (qtdGrupos > 12) throw new IllegalArgumentException("Máximo de 12 grupos");

        List<Time> ordenados = new ArrayList<>(times);
        ordenados.sort(Comparator.comparingDouble(Time::getNotaMedia).reversed());

        this.grupos = new ArrayList<>(qtdGrupos);
        for (int g = 0; g < qtdGrupos; g++) {
            this.grupos.add(new Grupo(new ArrayList<>(timesPorGrupo), (byte) (g + 1)));
        }

        for (int i = 0; i < qtdGrupos * timesPorGrupo; i++) {
            int rodada = i / qtdGrupos;
            int posicao = i % qtdGrupos;
            int g = rodada % 2 == 0 ? posicao : qtdGrupos - 1 - posicao;
            this.grupos.get(g).getTimes().add(ordenados.get(i));
        }

        ordenados = null; //limpa a lista temporária da memória
    }

    @Override
    public void gerarPartidas() {
        for (Grupo grupo : grupos) {
            List<Time> times = grupo.getTimes();
            int n = times.size();

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    Time a = times.get(i);
                    Time b = times.get(j);

                    grupo.addPartidas(new Partida(a, b, false));        // turno
                    if (this.turnoEReturno) {
                        grupo.addPartidas(new Partida(b, a, false));    // returno (mando invertido)
                    }
                }
            }
        }
    }

    @Override
    public List<Time> getClassificados() {
        if (grupos == null || grupos.isEmpty()) {
            throw new TorneioInvalidoException("Os grupos ainda não foram gerados.");
        }

        Comparator<Time> comparador = Comparator.comparingInt(Time::getPontos)
                .thenComparingInt(Time::getSaldo)
                .reversed();

        List<Time> classificados = new ArrayList<>(grupos.size() * classificadosPorGrupo);

        for (Grupo grupo : grupos) {
            List<Time> times = grupo.getTimes();
            times.sort(comparador);
            for (int i = 0; i < classificadosPorGrupo; i++) {
                classificados.add(times.get(i));
            }
        }

        return classificados;
    }
}

