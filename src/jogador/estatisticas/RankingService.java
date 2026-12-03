package jogador.estatisticas;
import jogador.DesempenhoJogador;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import racha.GerenciadorRachas;
import racha.Racha;
import racha.RachaException;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

import fases.Partida;

import java.util.HashMap;

import jogador.Posicao;
public class RankingService {
    private final JogadoresCadastrados cadastro;
    private final GerenciadorRachas gerenciadorRachas;


    public RankingService(JogadoresCadastrados cadastro, GerenciadorRachas gerenciadorRachas){
        if(cadastro == null){
            throw new RachaException("Cadastro inválido");
        }
        if(gerenciadorRachas == null){
            throw new RachaException("Gerenciador de rachas inválido");
        }

        this.cadastro = cadastro;
        this.gerenciadorRachas = gerenciadorRachas;
    }

    public List<Jogador> rankearPorNota(Posicao posicao){
        if(posicao == null){
            throw new RachaException("Posição inválida");
        }
        //Lista de jogadores.
        List<Jogador> jogadores = cadastro.listarJogadores();
        //Lista a ser preenchida com os jogadores rankeados.
        List<Jogador> ranking = new ArrayList<>();

        //Verificando se o jogador tem avaliações a serem consideradas, jogando na linha e no gol.
        for(Jogador j : jogadores){
            if(posicao.isLinha()){
                if(!j.getHistoricoNotasNaLinha().isEmpty()){
                    ranking.add(j);
                }
            } else {
                if(!j.getHistoricoNotasNoGol().isEmpty()){
                    ranking.add(j);
                }
            }
        }
        //Comparando as notas dos jogadores de linha ou goleiros.
        Comparator<Jogador> comparador = Comparator.comparingDouble((Jogador j) -> {double nota = j.getNotaGeral(posicao); return nota;});

        ranking.sort(comparador.reversed());

        return ranking;
    }

    private double obterValorEstatistica(Jogador j, TipoEstatistica tipo){
        
        EstatisticaJogador estatisticas =j.getEstatisticas();
        switch (tipo) {

            case CAMPEAO:
            return estatisticas.getTitulos(j);

            case ARTILHARIA:
            // Obter a quantidade de gols.
            return estatisticas.getGols();
            case ASSISTENCIA:
            // Obter a quantidade de assistências.
            return estatisticas.getAssistencias();

            case GOLEIRO_MENOS_VAZADO:
            // Calcular a média de gols sofridos.
            int partidas = estatisticas.getPartidasJogadas();
            if(partidas == 0){
                return -1.0;
            }
            return (double) estatisticas.getGolsSofridos() / partidas;

            default:
                throw new RachaException("Estatística inválida.");

    }

    public LiderEstatistica obterLider(TipoEstatistica tipo) {

        if (tipo == null) {
            throw new RachaException("Tipo de estatística inválido.");
        }

        List<Jogador> jogadores = cadastro.listarJogadores();

        List<Jogador> lideres = new ArrayList<>();

        double melhorValor = 0.0;

        for (Jogador j : jogadores) {

            double valor = obterValorEstatistica(j, tipo);

        // Ignorar jogadores que não podem participar.
            if (valor < 0) {
            continue;
            }

            boolean melhor;

            // Identificar qual critério de comparação utilizar.
            if (tipo == TipoEstatistica.GOLEIRO_MENOS_VAZADO) {
                melhor = valor < melhorValor;
            } else {
                melhor = valor > melhorValor;
            }

            // Verificar se encontramos um novo líder.
            if (lideres.isEmpty() || melhor) {

                lideres.clear(); // Remove os antigos lideres quando encontramos resultados melhores.
                lideres.add(j); // Adicona o novo lider ou o jogador empatado
                melhorValor = valor;

            } else if (Double.compare(valor, melhorValor) == 0) {

            // Em caso de empate, manter ambos os líderes.
                lideres.add(j);
            }
        }
        return new LiderEstatistica(tipo, lideres, melhorValor);
    }

    public Map<TipoEstatistica, LiderEstatistica> obterTodosLideres() {
        //Inicia um mapa vazio.
        Map<TipoEstatistica, LiderEstatistica> todosLideres = new HashMap<>();
        //Percorre o enum com os tipos de estatistica.
        for (TipoEstatistica tipo : TipoEstatistica.values()) {
            // Usamos o metodo para buscar os lideres dos tipos de estatiscas.
            LiderEstatistica lider = obterLider(tipo);

            todosLideres.put(tipo, lider); // Preenchemos o map.
        }

        return todosLideres;
    }

    public LiderEstatistica artilheirosDoRacha(Racha r) {

        if (r == null) {
            throw new RachaException("Racha inválido.");
        }

        Map<Jogador, Integer> golsPorJogador = new HashMap<>();

        List<Jogador> lideres = new ArrayList<>();

        int maiorQuantidadeGols = 0;

        // Percorrer todas as partidas do racha.
        for (Partida p : r.getPartidas()) {

            // Considerar somente partidas encerradas.
            if (!p.isEncerrada()) {
            continue;
            }

            // Percorrer os desempenhos individuais.
            for (DesempenhoJogador d : p.getDesempenhos()) {
                //Identificamos quem marcou gols e quantos marcou.
                Jogador j = d.getJogador();

                int golsDaPartida = d.getGols();
                //Se o jogador nao tiver gols, contara como zero.
                int golsAnteriores = golsPorJogador.getOrDefault(j, 0);

                int totalGols = golsAnteriores + golsDaPartida;

                golsPorJogador.put(j, totalGols);
                //Acumula os gols por partida de cada racha.
            }
        }

        // Identificar os artilheiros.
        for (Jogador j : golsPorJogador.keySet()) {

            int gols = golsPorJogador.get(j);

            if (gols == 0) {
                continue;
            }

            if (gols > maiorQuantidadeGols) {

                lideres.clear();
                lideres.add(j);
                maiorQuantidadeGols = gols;

            } else if (gols == maiorQuantidadeGols) {

                lideres.add(j);
            }
        }

        return new LiderEstatistica(TipoEstatistica.ARTILHARIA,lideres,maiorQuantidadeGols);
    }
}
