package CLI;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import jogador.CadastroInvalidoException;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.NotaInvalidaException;

public class PedidosInformacoes {
    public static void pedirCadastro(Scanner sc, JogadoresCadastrados jc){
        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("O jogador possui um historico de partidas que queira utiliza-lo:");
                System.out.println("Sim(1) Não(0)");
                opcao = Leituras.lerOpcao(0, 1, sc);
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
        boolean cadastroValido = false;
        while (cadastroValido != true) {
            try {
                String nome = pedirNomeDisponivel(sc, jc);
                Posicao posicao = pedirPosicao(sc);
                EstatisticaJogador estatisticas = pedirEstatisticas(sc);
                List<Double> historico;
                if(posicao.isLinha()){
                    historico = pedirHistoricoLinha(sc);
                    jc.cadastrarJogador(nome, posicao, historico, null, estatisticas);
                }else{
                    historico = pedirHistoricoGol(sc);
                    jc.cadastrarJogador(nome, posicao, null, historico, estatisticas);
                }
                cadastroValido = true;
            } catch (CadastroInvalidoException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        Menus.menuJogadores(sc, jc);
    }
    public static void pedirCadastroIniciante(Scanner sc, JogadoresCadastrados jc){
        boolean cadastroValido = false;
        while (cadastroValido != true) {
            try {
                String nome = pedirNomeDisponivel(sc, jc);
                Posicao posicao = pedirPosicao(sc);
                double notaInicial = pedirNotaInicial(sc);
                jc.cadastrarJogador(nome, posicao, notaInicial);
                cadastroValido = true;
            } catch (CadastroInvalidoException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        Menus.menuJogadores(sc, jc);
    }
    public static String pedirNome(Scanner sc){
        System.out.println("Nome do Jogador: ");
        return sc.nextLine();   
    }
    private static String pedirNomeDisponivel(Scanner sc, JogadoresCadastrados jc){
        while (true) {
            try {
                return jc.validarNomeDisponivel(pedirNome(sc));
            } catch (CadastroInvalidoException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
    }
    public static Posicao pedirPosicao(Scanner sc){
        while (true) {
            System.out.println("Posição");
            System.out.println("1 - Goleiro");
            System.out.println("2 - Zagueiro");
            System.out.println("3 - Meio Campo");
            System.out.println("4 - Atacante");
            int opcao = Leituras.lerInteiro(sc, "Escolha uma posição: ");
            switch (opcao) {
                case 1:
                    return Posicao.goleiro;
                case 2:
                    return Posicao.zagueiro;
                case 3:
                    return Posicao.meioCampo;
                case 4:
                    return Posicao.atacante;
                default:
                    System.out.println("Opção inválida. Escolha uma posição entre 1 e 4.\n");
            }
        }
    }
    public static double pedirNotaInicial(Scanner sc){
        while (true) {
            double nota = Leituras.lerDouble(sc, "Nota Inicial: ");
            try {
                Jogador.validarNota(nota);
                return nota;
            } catch (NotaInvalidaException e) {
                System.out.println("Nota inválida. Digite um valor entre 0 e 10.");
            }
        }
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
                double nota = Double.parseDouble(entrada);
                Jogador.validarNota(nota);
                historicoNaoVerificado.add(nota);
                i++;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite uma nota numérica ou pressione Enter para encerrar.");
            } catch (NotaInvalidaException e) {
                System.out.println("Nota inválida. Digite um valor entre 0 e 10.");
            }
        }
        Jogador.adicionarNotasValidadas(historicoNaoVerificado, historicoVerificado, "Nota na linha");
        return historicoVerificado;
    }
    public static List<Double> pedirHistoricoGol(Scanner sc){
        System.out.println("Historico de notas na Gol");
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
                double nota = Double.parseDouble(entrada);
                Jogador.validarNota(nota);
                historicoNaoVerificado.add(nota);
                i++;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite uma nota numérica ou pressione Enter para encerrar.");
            } catch (NotaInvalidaException e) {
                System.out.println("Nota inválida. Digite um valor entre 0 e 10.");
            }
        }
        Jogador.adicionarNotasValidadas(historicoNaoVerificado, historicoVerificado, "Nota no gol");
        return historicoVerificado;
    }
    public static EstatisticaJogador pedirEstatisticas(Scanner sc){
        System.out.println("Estatisticas");
        int gols = Leituras.lerInteiroNaoNegativo(sc, "Numero de gols: ");
        int assistencias = Leituras.lerInteiroNaoNegativo(sc, "Numero de assistencias: ");
        int golsSofridos = Leituras.lerInteiroNaoNegativo(sc, "Numero de gols sofridos: ");
        int vitorias = Leituras.lerInteiroNaoNegativo(sc, "Numero de vitorias: ");
        int titulos = Leituras.lerInteiroNaoNegativo(sc, "Numero de titulos: ");
        int partidasJogadas = Leituras.lerInteiroNaoNegativo(sc, "Numero de partidas jogadas: ");
        return new EstatisticaJogador(gols, assistencias, golsSofridos, vitorias, titulos, partidasJogadas);
    }
    public static void pedirRemocao(Scanner sc, JogadoresCadastrados jc){
        long id = Leituras.lerLong(sc, "Digite o id do jogador a ser removido: ");
        jc.removerJogador(id);
    }
    public static void pedirBusca(Scanner sc, JogadoresCadastrados jc){
        long id = Leituras.lerLong(sc, "Digite o id do jogador (0 para voltar): ");
        if (id == 0) {
            Menus.menuJogadores(sc, jc);
            return;
        }

        Optional<Jogador> resultado = jc.buscarJogador(id);
        if (resultado.isPresent()) {
            System.out.println("Jogador encontrado "+ resultado.get().getNome());
            
            int opcao = 0;
            boolean entradaValida = false;
            while (entradaValida != true) {
                try {
                    System.out.println("Deseja acessa-lo? Sim(1) Não(0)");
                    opcao = Leituras.lerOpcao(0, 1, sc);
                    entradaValida = true;
                } catch (OpcaoInvalidaException e) {
                    System.out.println("ERRO: " + e.getMessage());
                    System.out.println("Tente novamente.\n");
                }
            }
            switch (opcao) {
                case 0: 
                    pedirBusca(sc, jc);   
                    break;
                case 1:
                    Menus.menuJogador(sc, resultado.get(), jc);
                    break;
            }

        } else {
            System.out.println("Jogador não encontrado");
            pedirBusca(sc, jc);
        }
    }
    public static void pedirLista(Scanner sc, JogadoresCadastrados jc){
        List<Jogador> jogadores = jc.listarJogadores();
        System.out.println("Jogadores cadastrados: ");
        if (jogadores.isEmpty()) {
            System.out.println("Não há jogadores cadastrados.");
            Menus.menuJogadores(sc, jc);
            return;
        }

        for (int i = 0; i < jogadores.size(); i++) {
            Jogador jogador = jogadores.get(i);
            System.out.println((i + 1) + " - " + jogador.getNome() + " id: " + jogador.getId());
        }

        while (true) {
            int opcao = Leituras.lerInteiro(sc, "Digite o número do jogador para acessar (0 para voltar): ");
            if (opcao == 0) {
                Menus.menuJogadores(sc, jc);
                return;
            }
            if (opcao > 0 && opcao <= jogadores.size()) {
                Menus.menuJogador(sc, jogadores.get(opcao - 1), jc);
                return;
            }
            System.out.println("Opção inválida. Escolha um jogador listado ou 0 para voltar.");
        }
    }

}
