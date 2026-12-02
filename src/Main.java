import jogador.*;
import jogador.estatisticas.EstatisticaJogador;

import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;

import java.util.ArrayList;
import java.util.List;
public class Main{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        JogadoresCadastrados jogadores = new JogadoresCadastrados();
        menuPrincipal(sc, jogadores);
        sc.close();
    }
    public static void menuPrincipal(Scanner sc, JogadoresCadastrados jc){
        System.out.println("=====Racha do TT=====");
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Funcionalidades:");
                System.out.println("0 - Encerrar programa");
                System.out.println("1 - Jogadores");
                opcao = lerOpcao(0, 1, sc);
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
    public static int lerOpcao(int primeira, int ultima, Scanner sc) throws OpcaoInvalidaException{
        int opcao;

        try {
            System.out.print("Escolha uma opção: ");
            opcao = sc.nextInt();

        } catch (InputMismatchException e) {

            sc.nextLine(); // Limpa a entrada inválida

            throw new OpcaoInvalidaException(
                "VEntrada Inválida"
            );
        }

        // Verifica se a funcionalidade existe
        if (opcao < primeira || opcao > ultima) {

            throw new OpcaoInvalidaException(
                "Essa funcionalidade não existe!"
            );
        }

        return opcao;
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
                opcao = lerOpcao(0, 4, sc);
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
                pedirCadastro(sc, jc);
                break;
                
            case 2:
                pedirRemocao(sc, jc);
                break;
            case 3:
                pedirBusca(sc, jc);
                break;
            case 4:
                pedirLista(jc);
                break;
        }
    }
    public static void pedirCadastro(Scanner sc, JogadoresCadastrados jc){
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("O jogador possui um historico de partidas que queira utiliza-lo:");
                System.out.println("Sim(1) Não(0)");
                opcao = lerOpcao(0, 1, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                pedirCadastroIniciante(sc, jc);    
                break;
            case 1:
                pedirCadastroVeterano(sc, jc);
                break;
        }
    }
    public static void pedirCadastroVeterano(Scanner sc, JogadoresCadastrados jc){
        sc.nextLine();
        String nome = pedirNome(sc);
        Posicao posicao = pedirPosicao(sc);
        EstatisticaJogador estatisticas = pedirEstatisticas(sc);
        sc.nextLine();
        List<Double> historico;
        if(posicao.isLinha()){
            historico = pedirHistoricoLinha(sc);
            jc.cadastrarJogador(nome, posicao, historico, null, estatisticas);
        }else{
            historico = pedirHistoricoGol(sc);
            jc.cadastrarJogador(nome, posicao, null, historico, estatisticas);
        }
    }
    public static void pedirCadastroIniciante(Scanner sc, JogadoresCadastrados jc){
        sc.nextLine();
        String nome = pedirNome(sc);
        Posicao posicao = pedirPosicao(sc);
        Double notaInicial = pedirNotaInicial(sc);
        jc.cadastrarJogador(nome, posicao, notaInicial);
    }
    public static String pedirNome(Scanner sc){
        System.out.println("Nome do Jogador: ");
        return sc.nextLine();   
    }
    public static Posicao pedirPosicao(Scanner sc){
        int opcao = -1;
        Posicao posicao = null;
        System.out.println("Posição");
        System.out.println("1 - Goleiro");
        System.out.println("2 - Zagueiro");
        System.out.println("3 - Meio Campo");
        System.out.println("4 - Atacante");
        opcao = sc.nextInt();
        switch (opcao) {
            case 1:
                posicao = Posicao.goleiro;
                break;
                
            case 2:
                posicao = Posicao.zagueiro;
                break;
            case 3:
                posicao = Posicao.meioCampo;
                break;
            case 4:
                posicao = Posicao.atacante;
                break;
            default:
                break;
        }
        return posicao;
    }
    public static double pedirNotaInicial(Scanner sc){
        System.out.println("Nota Inicial: ");
        return sc.nextDouble();
    }
    public static List<Double> pedirHistoricoLinha(Scanner sc){
        System.out.println("Historico de notas na linha");
        System.out.println("Pressione Enter sem digitar uma nota para encerrar");
        List<Double> historicoNaoVerificado = new ArrayList<>();
        List<Double> historicoVerificado = new ArrayList<>();
        int i = 0;
        while (true) {
            System.out.println("Nota " + i + ":");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                break;
            }
            try {
                historicoNaoVerificado.add(Double.parseDouble(entrada));
                i++;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite uma nota numérica ou pressione Enter para encerrar.");
            }
        }
        Jogador.adicionarNotasValidadas(historicoNaoVerificado, historicoVerificado, "Nota na linha");
        return historicoVerificado;
    }
    public static List<Double> pedirHistoricoGol(Scanner sc){
        System.out.println("Historico de notas na Gol");
        System.out.println("Ao encerrar insira -1");
        List<Double> historicoNaoVerificado = new ArrayList<>();
        List<Double> historicoVerificado = new ArrayList<>();
        double nota = -2;
        int i = 0;
        while (nota != -1) {
            System.out.println("Nota " + i + ":");
            nota = sc.nextDouble();
            historicoNaoVerificado.add(nota);
            i++;
        }
        Jogador.adicionarNotasValidadas(historicoNaoVerificado, historicoVerificado, null);
        return historicoVerificado;
    }
    public static EstatisticaJogador pedirEstatisticas(Scanner sc){
        System.out.println("Estatisticas");
        System.out.print("Numero de gols: ");
        int gols = sc.nextInt();
        System.out.print("Numero de assistencias: ");
        int assistencias = sc.nextInt();
        System.out.print("Numero de gols sofridos: ");
        int golsSofridos = sc.nextInt();
        System.out.print("Numero de vitorias: ");
        int vitorias = sc.nextInt();
        System.out.print("Numero de titulos: ");
        int titulos = sc.nextInt();
        System.out.print("Numero de partidas jogadas: ");
        int partidasJogadas = sc.nextInt();
        return new EstatisticaJogador(gols, assistencias, golsSofridos, vitorias, titulos, partidasJogadas);
    }
    public static void pedirRemocao(Scanner sc, JogadoresCadastrados jc){
        System.out.println("Digite o id do jogador a ser removido:");
        long id = sc.nextLong();
        jc.removerJogador(id);
    }
    public static void pedirBusca(Scanner sc, JogadoresCadastrados jc){
        System.out.println("Digite o id do jogador: ");
        long id = sc.nextLong();
        Optional<Jogador> resultado = jc.buscarJogador(id);
        if (resultado.isPresent()) {
            System.out.println(resultado.get().getNome());
        } else {
            System.out.println("Jogador não encontrado");
        }
    }
    public static void pedirLista(JogadoresCadastrados jc){
        System.out.println("Jogadores cadastrados: ");
        int i = 0;
        for(Jogador j : jc.listarJogadores()){
            System.out.println(i + " - " + j.getNome() + " id: " + j.getId());
            i++;
        }
    }
}