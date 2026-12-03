package CLI;
import CLI.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.estatisticas.EstatisticaJogador;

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
