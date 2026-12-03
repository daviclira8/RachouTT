import jogador.*;
import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.NotaInvalidaException;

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
            opcao = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new OpcaoInvalidaException("Entrada Inválida");
        }

        // Verifica se a funcionalidade existe
        if (opcao < primeira || opcao > ultima) {

            throw new OpcaoInvalidaException(
                "Essa funcionalidade não existe!"
            );
        }

        return opcao;
    }
    private static int lerInteiro(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }
    private static int lerInteiroNaoNegativo(Scanner sc, String mensagem){
        while (true) {
            int valor = lerInteiro(sc, mensagem);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("Valor inválido. Digite um número não negativo.");
        }
    }
    private static long lerLong(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }
    private static double lerDouble(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número.");
            }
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
                pedirLista(sc, jc);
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
                opcao = lerOpcao(0, 2, sc);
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
                exibirJogador(j);
                menuJogador(sc, j, jc);
                break;
                
            case 2:
                
                break;
        }
    }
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
                opcao = lerOpcao(0, 1, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        switch (opcao) {
            case 0: 
                menuJogador(sc, j, null);    
                break;
            case 1:
                j.setPosicao(pedirPosicao(sc));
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
        menuJogadores(sc, jc);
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
        menuJogadores(sc, jc);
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
            int opcao = lerInteiro(sc, "Escolha uma posição: ");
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
            double nota = lerDouble(sc, "Nota Inicial: ");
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
        int gols = lerInteiroNaoNegativo(sc, "Numero de gols: ");
        int assistencias = lerInteiroNaoNegativo(sc, "Numero de assistencias: ");
        int golsSofridos = lerInteiroNaoNegativo(sc, "Numero de gols sofridos: ");
        int vitorias = lerInteiroNaoNegativo(sc, "Numero de vitorias: ");
        int titulos = lerInteiroNaoNegativo(sc, "Numero de titulos: ");
        int partidasJogadas = lerInteiroNaoNegativo(sc, "Numero de partidas jogadas: ");
        return new EstatisticaJogador(gols, assistencias, golsSofridos, vitorias, titulos, partidasJogadas);
    }
    public static void pedirRemocao(Scanner sc, JogadoresCadastrados jc){
        long id = lerLong(sc, "Digite o id do jogador a ser removido: ");
        jc.removerJogador(id);
    }
    public static void pedirBusca(Scanner sc, JogadoresCadastrados jc){
        long id = lerLong(sc, "Digite o id do jogador (0 para voltar): ");
        if (id == 0) {
            menuJogadores(sc, jc);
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
                    opcao = lerOpcao(0, 1, sc);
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
                    menuJogador(sc, resultado.get(), jc);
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
            menuJogadores(sc, jc);
            return;
        }

        for (int i = 0; i < jogadores.size(); i++) {
            Jogador jogador = jogadores.get(i);
            System.out.println((i + 1) + " - " + jogador.getNome() + " id: " + jogador.getId());
        }

        while (true) {
            int opcao = lerInteiro(sc, "Digite o número do jogador para acessar (0 para voltar): ");
            if (opcao == 0) {
                menuJogadores(sc, jc);
                return;
            }
            if (opcao > 0 && opcao <= jogadores.size()) {
                menuJogador(sc, jogadores.get(opcao - 1), jc);
                return;
            }
            System.out.println("Opção inválida. Escolha um jogador listado ou 0 para voltar.");
        }
    }
}