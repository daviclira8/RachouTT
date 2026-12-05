package CLI;
import CLI.*;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import racha.GerenciadorRachas;
import racha.*;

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
                PedidosInformacoes.pedirCadastro(sc, jc);
                break;
                
            case 2:
                PedidosInformacoes.pedirRemocao(sc, jc);
                break;
            case 3:
                PedidosInformacoes.pedirBusca(sc, jc);
                break;
            case 4:
                PedidosInformacoes.pedirLista(sc, jc);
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
                opcao = Leituras.lerOpcao(0, 4, sc);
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
        }
    }
}
