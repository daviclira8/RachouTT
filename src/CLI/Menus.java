package CLI;
import CLI.*;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;

public class Menus {
    public static void menuPrincipal(Scanner sc, JogadoresCadastrados jc){
        System.out.println("=====Racha do TT=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Encerrar programa");
                System.out.println("1 - Jogadores");
                opcao = Leituras.lerOpcao(0, 1, sc);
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
                menuJogadores(sc, jc);
                break;
        }
    }
    public static void menuJogadores(Scanner sc, JogadoresCadastrados jc){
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
                menuPrincipal(sc, jc);    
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
    public static void menuJogador(Scanner sc, Jogador j, JogadoresCadastrados jc){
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
                menuPrincipal(sc, jc);    
                break;
            case 1:
                Funcoes.exibirJogador(j);
                menuJogador(sc, j, jc);
                break;
                
            case 2:
                
                break;
        }
    }
    
}
