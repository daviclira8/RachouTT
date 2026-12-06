package CLI;
import CLI.*;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.estatisticas.TipoEstatistica;
import racha.*;
import fases.Partida;

public class Menus {
    public static void menuPrincipal(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
        System.out.println("=====Racha do TT=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Encerrar programa");
                System.out.println("1 - Jogadores");
                System.out.println("2 - Gerenciamento Racha");
                System.out.println("3 - Ranking");
                opcao = Leituras.lerOpcao(0, 3, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
            
        }
        switch (opcao) {
            case 0:
                
                break;
        
            case 1:
                menuJogadores(sc, jc, gr);
                break;
            case 2:
                menuGerenciamentoRacha(sc, gr, jc);
                break;
            case 3:
                menuRanking(sc, jc, gr);
                break;
        }
    }
    public static void menuJogadores(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
        System.out.println("=====Jogadores=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Cadastrar Jogador");
                System.out.println("2 - Remover Jogador");
                System.out.println("3 - Buscar Jogador");
                System.out.println("4 - Listar Jogador");
                opcao = Leituras.lerOpcao(0, 4, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                menuPrincipal(sc, jc, gr);    
                break;
            case 1:
                PedidosInformacoes.pedirCadastro(sc, jc, gr);
                break;
                
            case 2:
                PedidosInformacoes.pedirRemocao(sc, jc);
                break;
            case 3:
                PedidosInformacoes.pedirBusca(sc, jc, gr);
                break;
            case 4:
                PedidosInformacoes.pedirLista(sc, jc, gr);
                break;
        }
    }
    public static void menuJogador(Scanner sc, Jogador j, JogadoresCadastrados jc, GerenciadorRachas gr){
        //voltar
        //Exibir informações 
        //editar informações
        System.out.println("=====Jogador " + j.getNome() + "=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Exibir Jogador");
                System.out.println("2 - Editar Jogador");
                opcao = Leituras.lerOpcao(0, 2, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                menuPrincipal(sc, jc, gr);    
                break;
            case 1:
                Funcoes.exibirJogador(j);
                menuJogador(sc, j, jc, gr);
                break;
                
            case 2:
                Funcoes.editarJogador(sc, j, jc);
                menuJogador(sc, j, jc, gr);
                break;
        }
    }
    public static void menuGerenciamentoRacha(Scanner sc, GerenciadorRachas gr, JogadoresCadastrados jc){
        System.out.println("=====Gerenciador de Rachas=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Lista de Rachas");
                System.out.println("2 - Criar Racha");
                System.out.println("3 - Buscar Racha");
                System.out.println("4 - Procurar proximo Racha");
                opcao = Leituras.lerOpcao(0, 4, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                menuPrincipal(sc, jc, gr);    
                break;
            case 1:
                PedidosInformacoes.pedirListaRachas(sc, gr, jc);
                break;
                
            case 2:
                PedidosInformacoes.pedirCriacaoRacha(sc, gr, jc);
                break;
            case 3:
                PedidosInformacoes.pedirBuscaRacha(sc, gr, jc);
                break;
            case 4:
                PedidosInformacoes.pedirProximoRacha(sc, gr, jc);
                break;
        }
    }
    public static void menuRacha(Scanner sc, Racha r, GerenciadorRachas gr, JogadoresCadastrados jc){
        //voltar
        //Exibir informações 
        //editar informações
        System.out.println("=====Racha " + r.getId() + "=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Exibir Racha");
                System.out.println("2 - Adicionar Jogador");
                System.out.println("3 - Remover Jogador");
                System.out.println("4 - Criar times");
                System.out.println("5 - Fase de Grupos");
                System.out.println("6 - Mata-Mata");
                opcao = Leituras.lerOpcao(0, 6, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0:
                menuGerenciamentoRacha(sc, gr, jc);    
                break;
            case 1:
                Funcoes.exibirRacha(sc, r);
                menuRacha(sc, r, gr, jc);
                break;
            case 2:
                Funcoes.adicionarJogadorRacha(sc, r, jc);
                menuRacha(sc, r, gr, jc);
                break;
            case 3:
                Funcoes.removerJogadorRacha(sc, r, jc);
                menuRacha(sc, r, gr, jc);
                break;
            case 4:
                Funcoes.criarTimesRacha(sc, r);
                menuRacha(sc, r, gr, jc);
                break;
            case 5:
                menuFaseDeGrupos(sc, r, gr, jc);
                break;
            case 6:
                menuMataMata(sc, r, gr, jc);
                break;
        }
    }
    public static void menuFaseDeGrupos(Scanner sc, Racha r, GerenciadorRachas gr, JogadoresCadastrados jc){
        System.out.println("=====Fase de grupos=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Iniciar Fase de Grupos");
                System.out.println("2 - Registrar Partidas");
                System.out.println("3 - Ver Classificados");
                opcao = Leituras.lerOpcao(0, 3, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0:
                menuRacha(sc, r, gr, jc);
                break;
            case 1:
                Funcoes.comecarFaseDeGrupos(sc, r);
                menuRacha(sc, r, gr, jc);
                break;

            case 2:
                Funcoes.registrarPartidas(sc, r);
                menuFaseDeGrupos(sc, r, gr, jc);
                break;
            case 3:
                Funcoes.verClassificadosAtuais(r);
                menuFaseDeGrupos(sc, r, gr, jc);
                break;
        }
    }
    public static void menuMataMata(Scanner sc, Racha r, GerenciadorRachas gr, JogadoresCadastrados jc){
        System.out.println("=====Mata Mata=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Iniciar Mata Mata");
                System.out.println("2 - Registrar Partidas");
                System.out.println("3 - Avançar Rodada");
                System.out.println("4 - Ver Chave / Campeão");
                System.out.println("5 - Finalizar Racha");
                opcao = Leituras.lerOpcao(0, 5, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0:
                menuRacha(sc, r, gr, jc);
                break;
            case 1:
                Funcoes.comecarMataMata(r);
                menuMataMata(sc, r, gr, jc);
                break;

            case 2:
                Funcoes.registrarPartidasMataMata(sc, r);
                menuMataMata(sc, r, gr, jc);
                break;
            case 3:
                Funcoes.avancarRodadaMataMata(r);
                menuMataMata(sc, r, gr, jc);
                break;
            case 4:
                Funcoes.verEstadoMataMata(r);
                menuMataMata(sc, r, gr, jc);
                break;
            case 5:
                Funcoes.finalizarRacha(r);
                menuRacha(sc, r, gr, jc);
                break;
        }
    }
    public static void menuPartida(Scanner sc, Partida p){
        if (p == null) {
            System.out.println("Partida inválida.");
            return;
        }

        while (true) {
            int opcao;
            while (true) {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Voltar");
                System.out.println("1 - Registrar");
                System.out.println("2 - Exibir");
                try {
                    opcao = Leituras.lerOpcao(0, 2, sc);
                    break;
                } catch (OpcaoInvalidaException e) {
                    System.out.println("ERRO: " + e.getMessage());
                    System.out.println("Tente novamente.\n");
                }
            }

            switch (opcao) {
                case 0:
                    return;
                case 1:
                    Funcoes.registrarPartida(sc, p);
                    break;
                case 2:
                    Funcoes.exibirPartida(p);
                    break;
            }
        }
    }
    public static void menuRanking(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
        while (true) {
            System.out.println("=====Ranking=====");
            int opcao;
            while (true) {
                try {
                    System.out.println("Funcionalidades:");
                    System.out.println("0 - Voltar");
                    System.out.println("1 - Títulos");
                    System.out.println("2 - Vices");
                    System.out.println("3 - Gols marcados");
                    System.out.println("4 - Assistências");
                    System.out.println("5 - Menos gols sofridos");
                    System.out.println("6 - Maior nota geral");
                    opcao = Leituras.lerOpcao(0, 6, sc);
                    break;
                } catch (OpcaoInvalidaException e) {
                    System.out.println("ERRO: " + e.getMessage());
                    System.out.println("Tente novamente.\n");
                }
            }

            switch (opcao) {
                case 0:
                    menuPrincipal(sc, jc, gr);
                    return;
                case 1:
                    Funcoes.exibirRanking(jc, TipoEstatistica.Titulo);
                    break;
                case 2:
                    Funcoes.exibirRanking(jc, TipoEstatistica.Vices);
                    break;
                case 3:
                    Funcoes.exibirRanking(jc, TipoEstatistica.GolsMarcados);
                    break;
                case 4:
                    Funcoes.exibirRanking(jc, TipoEstatistica.Assistencias);
                    break;
                case 5:
                    Funcoes.exibirRanking(jc, TipoEstatistica.MenosGolsSofridos);
                    break;
                case 6:
                    Funcoes.exibirRanking(jc, TipoEstatistica.MaiorNotaGeral);
                    break;
            }
        }
    }
}
