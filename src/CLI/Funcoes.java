package CLI;
import CLI.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.Time;
import jogador.estatisticas.EstatisticaJogador;
import racha.Racha;
import racha.RachaException;

public class Funcoes {
    public static void exibirJogador(Jogador j){
        Posicao posicao = j.getPosicao();
        EstatisticaJogador estatisticas = j.getEstatisticas();
        System.out.println("=====Informações=====");
        System.out.println("Nome: " + j.getNome());
        System.out.println("Id: " + j.getId());
        System.out.println("Posição: " + (posicao != null ? posicao.toString() : "Não informada") + "\n");
        System.out.println("=====Estatisticas=====");
        System.out.println("Gols: " + (estatisticas != null ? estatisticas.getGols() : 0));
        System.out.println("Assistencias: " + (estatisticas != null ? estatisticas.getAssistencias() : 0));
        System.out.println("Gols Sofridos: " + (estatisticas != null ? estatisticas.getGolsSofridos() : 0));
        System.out.println("Vitorias: " + (estatisticas != null ? estatisticas.getVitorias() : 0));
        System.out.println("Titulos: " + (estatisticas != null ? estatisticas.getTitulos() : 0));
        System.out.println("Partidas Jogadas: " + (estatisticas != null ? estatisticas.getPartidasJogadas() : 0));
        double notaGeral = posicao != null ? j.getNotaGeral(posicao) : 0.0;
        System.out.println("Nota Geral: " + notaGeral + "\n");
        System.out.println("=====Historico de Notas=====");
        int i = 0;
        List<Double> historico = new ArrayList<>();
        if (posicao != null) {
            historico = posicao.isLinha()
                    ? j.getHistoricoNotasNaLinha()
                    : j.getHistoricoNotasNoGol();
        }
        if (historico == null || historico.isEmpty()) {
            System.out.println("Não há histórico de notas.");
        } else {
            for (Double nota : historico) {
                System.out.println("Partida " + i + ": " + nota);
                i++;
            }
        }
    }
    public static void exibirRacha(Scanner sc, Racha r){
        System.out.println("=====Informações do Racha=====");
        System.out.println("Id: " + r.getId());
        System.out.println("Data: " + r.getData());
        System.out.println("Local: " + r.getLocal());
        System.out.println("Custo total: R$ " + r.getCustoTotal());
        System.out.println("Quantidade de times: " + r.getQtdTimes());
        System.out.println("Status: " + r.getStatus());

        List<Time> times = r.getTimes();
        List<Jogador> confirmados = new ArrayList<>(r.getConfirmados());
        confirmados.sort(Comparator.comparing(Jogador::getNome));
        Map<Jogador, Posicao> posicoesConfirmadas = r.getPosicoesConfirmadas();

        if (times.isEmpty()) {
            System.out.println("Os times ainda não foram sorteados.");
        } else {
            System.out.println("=====Times=====");
            for (int i = 0; i < times.size(); i++) {
                System.out.println((i + 1) + " - " + times.get(i).getNome());
            }
        }

        Map<Jogador, BigDecimal> pagamentos = null;
        if (confirmados.isEmpty()) {
            System.out.println("Não há jogadores confirmados.");
        } else {
            try {
                pagamentos = r.calcularPagamentos();
            } catch (RachaException e) {
                System.out.println("Pagamentos indisponíveis: " + e.getMessage());
            }

            System.out.println("=====Confirmações=====");
            for (Jogador jogador : confirmados) {
                Posicao posicao = posicoesConfirmadas.get(jogador);
                BigDecimal valor = pagamentos == null ? null : pagamentos.get(jogador);
                System.out.println(
                    jogador.getNome()
                    + " | Posição: " + (posicao == null ? "Não informada" : posicao)
                    + " | Valor a pagar: " + (valor == null ? "Indisponível" : "R$ " + valor)
                );
            }
        }

        while (true) {
            System.out.println("=====Acessar time ou jogador=====");
            for (int i = 0; i < times.size(); i++) {
                System.out.println((i + 1) + " - " + times.get(i).getNome());
            }
            for (int i = 0; i < confirmados.size(); i++) {
                System.out.println((times.size() + i + 1) + " - Jogador " + confirmados.get(i).getNome());
            }

            int opcao = Leituras.lerInteiro(sc, "Digite o número do time ou jogador (0 para voltar): ");
            if (opcao == 0) {
                return;
            }
            if (opcao > 0 && opcao <= times.size()) {
                Time time = times.get(opcao - 1);
                exibirTime(time);
                continue;
            }

            int indiceJogador = opcao - times.size() - 1;
            if (indiceJogador >= 0 && indiceJogador < confirmados.size()) {
                exibirJogador(confirmados.get(indiceJogador));
                continue;
            }
            System.out.println("Opção inválida. Escolha um time ou jogador listado, ou 0 para voltar.");
        }
    }
    public static void editarJogador(Scanner sc, Jogador j, JogadoresCadastrados jc){
        System.out.println("=====Edição=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Posição");
                opcao = Leituras.lerOpcao(0, 1, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                Menus.menuJogador(sc, j, null);    
                break;
            case 1:
                j.setPosicao(PedidosInformacoes.pedirPosicao(sc));
                break;
        }

    }
    
}
