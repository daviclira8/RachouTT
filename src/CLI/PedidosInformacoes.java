package CLI;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
import racha.GerenciadorRachas;
import racha.Racha;
import racha.RachaException;

public class PedidosInformacoes {
    public static void pedirCadastro(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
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
                pedirCadastroIniciante(sc, jc, gr);    
                break;
            case 1:
                pedirCadastroVeterano(sc, jc, gr);
                break;
        }
    }
    public static void pedirCadastroVeterano(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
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
        Menus.menuJogadores(sc, jc, gr);
    }
    public static void pedirCadastroIniciante(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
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
        Menus.menuJogadores(sc, jc, gr);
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
    public static void pedirCriacaoRacha(Scanner sc, GerenciadorRachas gr, JogadoresCadastrados jc){
        boolean rachaCriado = false;
        while (!rachaCriado) {
            try {
                LocalDate data = pedirData(sc);
                String local = pedirLocal(sc);
                BigDecimal custoTotal = pedirCustoTotal(sc);
                int qtdTimes = pedirQtdTimes(sc);
                Racha racha = gr.criarRacha(data, local, custoTotal, qtdTimes);
                System.out.println("Racha criado com sucesso. id: " + racha.getId() + " data: " + racha.getData());
                rachaCriado = true;
            } catch (RachaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }
        Menus.menuGerenciamentoRacha(sc, gr, jc);
    }
    public static LocalDate pedirData(Scanner sc){
        while (true) {
            System.out.print("Data do racha (AAAA-MM-DD): ");
            String entrada = sc.nextLine().trim();
            try {
                return LocalDate.parse(entrada);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
            }
        }
    }
    public static String pedirLocal(Scanner sc){
        while (true) {
            System.out.print("Local do racha: ");
            String local = sc.nextLine().trim();
            if (!local.isEmpty()) {
                return local;
            }
            System.out.println("Local inválido. Informe um local.");
        }
    }
    public static BigDecimal pedirCustoTotal(Scanner sc){
        while (true) {
            System.out.print("Custo total do racha: ");
            String entrada = sc.nextLine().trim().replace(',', '.');
            try {
                BigDecimal custoTotal = new BigDecimal(entrada);
                if (custoTotal.signum() >= 0) {
                    return custoTotal;
                }
                System.out.println("Custo inválido. Informe um valor não negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Custo inválido. Informe um valor numérico.");
            }
        }
    }
    public static int pedirQtdTimes(Scanner sc){
        while (true) {
            int qtdTimes = Leituras.lerInteiro(sc, "Quantidade de times (mínimo 2): ");
            if (qtdTimes >= 2) {
                return qtdTimes;
            }
            System.out.println("Quantidade inválida. Informe pelo menos 2 times.");
        }
    }
    public static void pedirRemocao(Scanner sc, JogadoresCadastrados jc){
        long id = Leituras.lerLong(sc, "Digite o id do jogador a ser removido: ");
        jc.removerJogador(id);
    }
    public static void pedirBusca(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
        long id = Leituras.lerLong(sc, "Digite o id do jogador (0 para voltar): ");
        if (id == 0) {
            Menus.menuJogadores(sc, jc, gr);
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
                    pedirBusca(sc, jc, gr);   
                    break;
                case 1:
                    Menus.menuJogador(sc, resultado.get(), jc, gr);
                    break;
            }

        } else {
            System.out.println("Jogador não encontrado");
            pedirBusca(sc, jc, gr);
        }
    }
    public static void pedirBuscaRacha(Scanner sc, GerenciadorRachas gr, JogadoresCadastrados jc){
        long id = Leituras.lerLong(sc, "Digite o id do racha (0 para voltar): ");
        if (id == 0) {
            Menus.menuGerenciamentoRacha(sc, gr, jc);
            return;
        }

        try {
            Racha racha = gr.buscarRacha(id);
            System.out.println("Racha encontrado id: " + racha.getId() + " data: " + racha.getData());

            int opcao = 0;
            boolean entradaValida = false;
            while (entradaValida != true) {
                try {
                    System.out.println("Deseja acessá-lo? Sim(1) Não(0)");
                    opcao = Leituras.lerOpcao(0, 1, sc);
                    entradaValida = true;
                } catch (OpcaoInvalidaException e) {
                    System.out.println("ERRO: " + e.getMessage());
                    System.out.println("Tente novamente.\n");
                }
            }
            switch (opcao) {
                case 0:
                    pedirBuscaRacha(sc, gr, jc);
                    break;
                case 1:
                    Menus.menuRacha(sc, racha, gr, jc);
                    break;
            }
        } catch (RachaException e) {
            System.out.println("ERRO: " + e.getMessage());
            System.out.println("Tente novamente.\n");
            pedirBuscaRacha(sc, gr, jc);
        }
    }
    public static void pedirProximoRacha(Scanner sc, GerenciadorRachas gr, JogadoresCadastrados jc){
        Optional<Racha> resultado = gr.getProximoRacha();
        if (resultado.isEmpty()) {
            System.out.println("Não há rachas futuros disponíveis.");
            Menus.menuGerenciamentoRacha(sc, gr, jc);
            return;
        }

        Racha racha = resultado.get();
        System.out.println("Próximo racha: id: " + racha.getId() + " data: " + racha.getData());

        int opcao = 0;
        boolean entradaValida = false;
        while (entradaValida != true) {
            try {
                System.out.println("Deseja acessá-lo? Sim(1) Não(0)");
                opcao = Leituras.lerOpcao(0, 1, sc);
                entradaValida = true;
            } catch (OpcaoInvalidaException e) {
                System.out.println("ERRO: " + e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }

        if (opcao == 1) {
            Menus.menuRacha(sc, racha, gr, jc);
        } else {
            Menus.menuGerenciamentoRacha(sc, gr, jc);
        }
    }
    public static void pedirLista(Scanner sc, JogadoresCadastrados jc, GerenciadorRachas gr){
        List<Jogador> jogadores = jc.listarJogadores();
        System.out.println("Jogadores cadastrados: ");
        if (jogadores.isEmpty()) {
            System.out.println("Não há jogadores cadastrados.");
            Menus.menuJogadores(sc, jc, gr);
            return;
        }

        for (int i = 0; i < jogadores.size(); i++) {
            Jogador jogador = jogadores.get(i);
            System.out.println((i + 1) + " - " + jogador.getNome() + " id: " + jogador.getId());
        }

        while (true) {
            int opcao = Leituras.lerInteiro(sc, "Digite o número do jogador para acessar (0 para voltar): ");
            if (opcao == 0) {
                Menus.menuJogadores(sc, jc, gr);
                return;
            }
            if (opcao > 0 && opcao <= jogadores.size()) {
                Menus.menuJogador(sc, jogadores.get(opcao - 1), jc, gr);
                return;
            }
            System.out.println("Opção inválida. Escolha um jogador listado ou 0 para voltar.");
        }
    }
    
    public static void pedirListaRachas(Scanner sc, GerenciadorRachas gr, JogadoresCadastrados jc){
        List<Racha> rachas = gr.getRachas();
        System.out.println("Rachas cadastrados: ");
        if (rachas.isEmpty()) {
            System.out.println("Não há rachas cadastrados.");
            Menus.menuGerenciamentoRacha(sc, gr, jc);
            return;
        }

        for (int i = 0; i < rachas.size(); i++) {
            Racha racha = rachas.get(i);
            System.out.println((i + 1) + " - id: " + racha.getId() + " data: " + racha.getData());
        }

        while (true) {
            int opcao = Leituras.lerInteiro(sc, "Digite o número do racha para acessar (0 para voltar): ");
            if (opcao == 0) {
                Menus.menuGerenciamentoRacha(sc, gr, jc);
                return;
            }
            if (opcao > 0 && opcao <= rachas.size()) {
                Menus.menuRacha(sc, rachas.get(opcao - 1), gr, jc);
                return;
            }
            System.out.println("Opção inválida. Escolha um racha listado ou 0 para voltar.");
        }
    }
    
}
