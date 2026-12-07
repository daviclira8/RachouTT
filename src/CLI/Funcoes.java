package CLI;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;
import fases.FaseDeGrupos;
import fases.Grupo;
import fases.MataMata;
import fases.Partida;
import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;
import jogador.Time;
import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.LiderEstatistica;
import jogador.estatisticas.TipoEstatistica;
import racha.GolsSofridosIncompativeisException;
import racha.Racha;
import racha.RachaException;
import racha.StatusRacha;
import sorteio.EstrategiaSorteio;
import sorteio.SorteioAleatorio;
import sorteio.SorteioEquilibrado;

public class Funcoes {
    public static void exibirRanking(JogadoresCadastrados jc, TipoEstatistica tipo) {
        LiderEstatistica liderEstatistica = new LiderEstatistica(tipo, jc);
        List<Jogador> ranking = liderEstatistica.getRanking();

        String titulo;
        switch (tipo) {
            case Titulo:
                titulo = "Títulos";
                break;
            case Vices:
                titulo = "Vices";
                break;
            case GolsMarcados:
                titulo = "Gols marcados";
                break;
            case Assistencias:
                titulo = "Assistências";
                break;
            case MenosGolsSofridos:
                titulo = "Menos gols sofridos";
                break;
            case MaiorNotaGeral:
                titulo = "Maior nota geral";
                break;
            default:
                titulo = "Ranking";
        }

        System.out.println("===== " + titulo + " =====");
        if (ranking.isEmpty()) {
            System.out.println("Não há jogadores cadastrados.");
            return;
        }

        for (int i = 0; i < ranking.size(); i++) {
            Jogador jogador = ranking.get(i);
            System.out.println(
                (i + 1) + " - " + jogador.getNome()
                + " | ID: " + jogador.getId()
                + " | " + titulo + ": " + liderEstatistica.valorDe(jogador)
            );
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
    public static void exibirTime(Scanner sc, Time time){
        System.out.println("=====Time " + time.getNome() + "=====");
        List<Jogador> jogadores = time.getJogadores();
        if (jogadores.isEmpty()) {
            System.out.println("Não há jogadores neste time.");
            return;
        }

        System.out.println("=====Jogadores=====");
        for (Jogador jogador : jogadores) {
            Posicao posicao = time.getPosicao(jogador);
            System.out.println(
                "Nome: " + jogador.getNome()
                + " | Posição: " + (posicao == null ? "Não informada" : posicao)
                + " | ID: " + jogador.getId()
            );
        }

        while (true) {
            long id = Leituras.lerLong(sc, "Digite o ID do jogador para acessar (0 para voltar): ");
            if (id == 0) {
                return;
            }

            Jogador jogadorSelecionado = null;
            for (Jogador jogador : jogadores) {
                if (jogador.getId() == id) {
                    jogadorSelecionado = jogador;
                    break;
                }
            }
            if (jogadorSelecionado == null) {
                System.out.println("Não há jogador com esse ID neste time.");
                continue;
            }
            exibirJogador(jogadorSelecionado);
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
                exibirTime(sc, time);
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

    public static void adicionarJogadorRacha(Scanner sc, Racha r, JogadoresCadastrados jc) {
        List<Jogador> jogadores = jc.listarJogadores();
        exibirJogadoresParaConfirmacao(jogadores);
        if (jogadores.isEmpty()) {
            return;
        }

        long id = Leituras.lerLong(sc, "Digite o ID do jogador para confirmar presença (0 para cancelar): ");
        if (id == 0) {
            return;
        }

        Jogador jogador = jc.buscarJogador(id).orElse(null);
        if (jogador == null) {
            System.out.println("Jogador não encontrado.");
            return;
        }

        try {
            r.confirmarPresenca(jogador, jogador.getPosicao());
            System.out.println("Presença confirmada para " + jogador.getNome() + ".");
        } catch (RachaException e) {
            System.out.println("Não foi possível confirmar a presença: " + e.getMessage());
        }
    }

    public static void removerJogadorRacha(Scanner sc, Racha r, JogadoresCadastrados jc) {
        List<Jogador> jogadores = jc.listarJogadores();
        exibirJogadoresParaConfirmacao(jogadores);
        if (jogadores.isEmpty()) {
            return;
        }

        long id = Leituras.lerLong(sc, "Digite o ID do jogador para remover a confirmação (0 para cancelar): ");
        if (id == 0) {
            return;
        }

        Jogador jogador = jc.buscarJogador(id).orElse(null);
        if (jogador == null) {
            System.out.println("Jogador não encontrado.");
            return;
        }

        try {
            r.removerConfirmacao(jogador);
            System.out.println("Confirmação removida para " + jogador.getNome() + ".");
        } catch (RachaException e) {
            System.out.println("Não foi possível remover a confirmação: " + e.getMessage());
        }
    }

    private static void exibirJogadoresParaConfirmacao(List<Jogador> jogadores) {
        System.out.println("=====Jogadores cadastrados=====");
        if (jogadores.isEmpty()) {
            System.out.println("Não há jogadores cadastrados.");
            return;
        }

        List<Jogador> jogadoresOrdenados = new ArrayList<>(jogadores);
        jogadoresOrdenados.sort(Comparator.comparingLong(Jogador::getId));
        for (Jogador jogador : jogadoresOrdenados) {
            System.out.println(
                "Nome: " + jogador.getNome()
                + " | Posição: " + (jogador.getPosicao() == null ? "Não informada" : jogador.getPosicao())
                + " | ID: " + jogador.getId()
                + " | Confirmado: " + (jogador.isConfirmado() ? "Sim" : "Não")
            );
        }
    }

    public static void criarTimesRacha(Scanner sc, Racha r) {
        List<String> nomesTimes = new ArrayList<>();
        for (int i = 1; i <= r.getQtdTimes(); i++) {
            String nome;
            do {
                System.out.print("Digite o nome do time " + i + ": ");
                nome = sc.nextLine().trim();
                if (nome.isEmpty()) {
                    System.out.println("O nome do time não pode ficar vazio.");
                }
            } while (nome.isEmpty());
            nomesTimes.add(nome);
        }

        System.out.println("Método de sorteio:");
        System.out.println("1 - Equilibrado");
        System.out.println("2 - Aleatório");
        int metodo;
        do {
            metodo = Leituras.lerInteiro(sc, "Escolha o método (1 ou 2): ");
            if (metodo != 1 && metodo != 2) {
                System.out.println("Opção inválida. Escolha 1 ou 2.");
            }
        } while (metodo != 1 && metodo != 2);

        EstrategiaSorteio estrategia = metodo == 1
                ? new SorteioEquilibrado()
                : new SorteioAleatorio();
        try {
            r.sortearTimes(estrategia, nomesTimes);
            System.out.println("Times criados e sorteados com sucesso.");
        } catch (RachaException e) {
            System.out.println("Não foi possível criar os times: " + e.getMessage());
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
                Menus.menuJogador(sc, j, jc, null);
                break;
            case 1:
                j.trocarPosicao(PedidosInformacoes.pedirPosicao(sc));
                break;
        }

    }
    
    public static void comecarFaseDeGrupos(Scanner sc, Racha r){
        if (r.getStatus() != StatusRacha.TIMES_SORTEADOS) {
            System.out.println("Sorteie os times antes de iniciar a fase de grupos.");
            return;
        }

        int quantidadeTimes = r.getTimes().size();
        int timesPorGrupo;
        while (true) {
            timesPorGrupo = Leituras.lerInteiro(sc, "Quantidade de times por grupo: ");
            if (timesPorGrupo < 2 || timesPorGrupo > quantidadeTimes) {
                System.out.println("Informe um valor entre 2 e " + quantidadeTimes + ".");
            } else if (quantidadeTimes % timesPorGrupo != 0) {
                System.out.println("A quantidade de times deve ser divisível igualmente entre os grupos.");
            } else if (quantidadeTimes / timesPorGrupo > 12) {
                System.out.println("A fase pode ter no máximo 12 grupos.");
            } else {
                break;
            }
        }

        int quantidadeGrupos = quantidadeTimes / timesPorGrupo;
        int classificadosPorGrupo;
        while (true) {
            classificadosPorGrupo = Leituras.lerInteiro(sc, "Classificados por grupo: ");
            if (classificadosPorGrupo < 1 || classificadosPorGrupo > timesPorGrupo) {
                System.out.println("Informe um valor entre 1 e " + timesPorGrupo + ".");
                continue;
            }

            int totalClassificados = quantidadeGrupos * classificadosPorGrupo;
            if ((totalClassificados & (totalClassificados - 1)) != 0) {
                System.out.println("O total de classificados deve ser uma potência de 2 para formar o mata-mata.");
                continue;
            }
            break;
        }

        System.out.println("Formato das partidas:");
        System.out.println("1 - Turno único");
        System.out.println("2 - Turno e returno");
        int formato;
        do {
            formato = Leituras.lerInteiro(sc, "Escolha o formato (1 ou 2): ");
            if (formato != 1 && formato != 2) {
                System.out.println("Opção inválida. Escolha 1 ou 2.");
            }
        } while (formato != 1 && formato != 2);

        try {
            r.iniciarFaseDeGrupos(timesPorGrupo, classificadosPorGrupo, formato == 2);
            System.out.println("Fase de grupos iniciada com sucesso. Grupos: " + quantidadeGrupos + ".");
        } catch (RachaException e) {
            System.out.println("Não foi possível iniciar a fase de grupos: " + e.getMessage());
        }
    }

    public static void registrarPartida(Scanner sc, Partida partida) {
        if (partida == null) {
            System.out.println("Partida inválida.");
            return;
        }
        if (partida.isEncerrada()) {
            System.out.println("Esta partida já foi encerrada.");
            return;
        }

        Time timeA = partida.getTimeA();
        Time timeB = partida.getTimeB();
        try {
            int golsA = registrarDesempenhosTime(sc, partida, timeA);
            int golsB = registrarDesempenhosTime(sc, partida, timeB);

            while (true) {
                try {
                    Time vencedorPenaltis = null;
                    if (partida.isMataMata() && golsA == golsB) {
                        vencedorPenaltis = pedirVencedorPenaltis(sc, timeA, timeB);
                    }
                    partida.registrarResultado(golsA, golsB, vencedorPenaltis);
                    break;
                } catch (GolsSofridosIncompativeisException erro) {
                    System.out.println("Desempenho inválido: " + erro.getMessage());
                    System.out.println("Corrija os desempenhos dos jogadores para continuar.");
                    golsA = corrigirDesempenhosTime(sc, partida, timeA);
                    golsB = corrigirDesempenhosTime(sc, partida, timeB);
                }
            }
            System.out.println(
                    "Placar final: " + timeA.getNome() + " " + golsA
                            + " x " + golsB + " " + timeB.getNome()
                            + (partida.getVencedorPenaltis().isPresent()
                            ? " (pênaltis: " + partida.getVencedorPenaltis().get().getNome() + ")"
                            : ""));
        } catch (RachaException | IllegalArgumentException e) {
            System.out.println("Não foi possível registrar a partida: " + e.getMessage());
        }
    }

    private static Time pedirVencedorPenaltis(Scanner sc, Time timeA, Time timeB) {
        System.out.println("A partida terminou empatada. Quem venceu nos pênaltis?");
        System.out.println("1 - " + timeA.getNome());
        System.out.println("2 - " + timeB.getNome());
        int escolha;
        do {
            escolha = Leituras.lerInteiro(sc, "Escolha o time vencedor: ");
            if (escolha != 1 && escolha != 2) {
                System.out.println("Opção inválida. Escolha 1 ou 2.");
            }
        } while (escolha != 1 && escolha != 2);
        return escolha == 1 ? timeA : timeB;
    }

    private static int registrarDesempenhosTime(Scanner sc, Partida partida, Time time) {
        return registrarDesempenhosTime(sc, partida, time, false);
    }

    private static int corrigirDesempenhosTime(Scanner sc, Partida partida, Time time) {
        return registrarDesempenhosTime(sc, partida, time, true);
    }

    private static int registrarDesempenhosTime(Scanner sc, Partida partida, Time time, boolean corrigindo) {
        System.out.println("=====Desempenho dos jogadores do " + time.getNome() + "=====");
        int golsTime = 0;

        for (Jogador jogador : time.getJogadores()) {
            System.out.println("Jogador: " + jogador.getNome());
            int gols = Leituras.lerInteiroNaoNegativo(sc, "Gols: ");
            int assistencias = Leituras.lerInteiroNaoNegativo(sc, "Assistências: ");
            int golsSofridos = Leituras.lerInteiroNaoNegativo(sc, "Gols sofridos: ");

            if (corrigindo) {
                partida.corrigirDesempenhoPartidaJogador(
                        jogador, gols, assistencias, golsSofridos, time);
            } else {
                partida.registrarDesempenhoPartidaJogador(
                        jogador, gols, assistencias, golsSofridos, time);
            }
            golsTime += gols;
        }

        return golsTime;
    }

    public static void exibirPartida(Partida partida) {
        if (partida == null) {
            System.out.println("Partida inválida.");
            return;
        }

        Time timeA = partida.getTimeA();
        Time timeB = partida.getTimeB();
        System.out.println("=====Partida " + partida.getId() + "=====");
        if (partida.isEncerrada()) {
            String vencedorPenaltis = partida.getVencedorPenaltis()
                    .map(vencedor -> " (pênaltis: " + vencedor.getNome() + ")")
                    .orElse("");
            System.out.println(
                    "Placar: " + timeA.getNome() + " " + partida.getGolsA()
                            + " x " + partida.getGolsB() + " " + timeB.getNome()
                            + vencedorPenaltis);
        } else {
            System.out.println("Placar: ainda não registrado");
        }

        exibirJogadoresDaPartida(partida, timeA);
        exibirJogadoresDaPartida(partida, timeB);
    }

    public static void registrarPartidas(Scanner sc, Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        Optional<FaseDeGrupos> faseOpcional = r.getFaseDeGrupos();
        if (faseOpcional.isEmpty()) {
            System.out.println("A fase de grupos ainda não foi iniciada.");
            return;
        }

        FaseDeGrupos fase = faseOpcional.get();
        List<Grupo> grupos = fase.getGrupos();
        boolean possuiPartidas = grupos.stream().anyMatch(grupo -> !grupo.getPartidas().isEmpty());
        if (!possuiPartidas) {
            System.out.println("A fase de grupos não possui partidas.");
            return;
        }

        while (true) {
            for (Grupo grupo : grupos) {
                System.out.println("=====Grupo " + grupo.getId() + "=====");
                for (Partida partida : grupo.getPartidas()) {
                    Time timeA = partida.getTimeA();
                    Time timeB = partida.getTimeB();
                    String placar = partida.isEncerrada()
                            ? timeA.getNome() + " " + partida.getGolsA()
                                    + " x " + partida.getGolsB() + " " + timeB.getNome()
                            : "Não registrada";

                    System.out.println(
                            "ID: " + partida.getId() + " | "
                                    + timeA.getNome() + " x " + timeB.getNome()
                                    + " | Placar: " + placar);
                }
            }

            long idPartida = Leituras.lerLong(sc, "ID da partida para acessar (0 para voltar): ");
            if (idPartida == 0) {
                return;
            }

            Partida partidaSelecionada = null;
            for (Grupo grupo : grupos) {
                for (Partida partida : grupo.getPartidas()) {
                    if (partida.getId() == idPartida) {
                        partidaSelecionada = partida;
                        break;
                    }
                }
                if (partidaSelecionada != null) {
                    break;
                }
            }

            if (partidaSelecionada == null) {
                System.out.println("Não foi encontrada uma partida de grupos com esse ID.");
            } else {
                Menus.menuPartida(sc, partidaSelecionada);
            }
        }
    }

    public static void verClassificadosAtuais(Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        Optional<FaseDeGrupos> faseOpcional = r.getFaseDeGrupos();
        if (faseOpcional.isEmpty()) {
            System.out.println("A fase de grupos ainda não foi iniciada.");
            return;
        }

        FaseDeGrupos fase = faseOpcional.get();
        List<Time> classificados = fase.getClassificados();
        List<Grupo> grupos = fase.getGrupos();
        System.out.println("=====Classificados atuais por grupo=====");
        int classificadosPorGrupo = grupos.isEmpty() ? 0 : classificados.size() / grupos.size();
        int indiceClassificado = 0;
        for (Grupo grupo : grupos) {
            System.out.println("=====Grupo " + grupo.getId() + "=====");
            if (classificadosPorGrupo == 0) {
                System.out.println("Nenhum time classificado neste grupo.");
                continue;
            }
            for (int i = 0; i < classificadosPorGrupo; i++) {
                Time time = classificados.get(indiceClassificado++);
                System.out.println(time.getNome() + " - " + time.getPontos() + " pontos");
            }
        }

        List<Partida> partidas = fase.getPartidas();
        boolean definitivo = !partidas.isEmpty();
        for (Partida partida : partidas) {
            if (!partida.isEncerrada()) {
                definitivo = false;
                break;
            }
        }

        if (definitivo) {
            System.out.println("Classificação definitiva: sim. Todas as partidas foram encerradas.");
        } else if (partidas.isEmpty()) {
            System.out.println("Classificação definitiva: não. Ainda não há partidas geradas.");
        } else {
            System.out.println("Classificação definitiva: não. Ainda existem partidas não encerradas.");
        }
    }

    public static void comecarMataMata(Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        try {
            r.iniciarEliminatorias();
            System.out.println("Mata-mata iniciado com sucesso.");
        } catch (RachaException e) {
            System.out.println("Não foi possível iniciar o mata-mata: " + e.getMessage());
        }
    }

    public static void registrarPartidasMataMata(Scanner sc, Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        Optional<MataMata> faseOpcional = r.getFaseEliminatoria();
        if (faseOpcional.isEmpty()) {
            System.out.println("O mata-mata ainda não foi iniciado.");
            return;
        }

        List<Partida> partidas = faseOpcional.get().getPartidas();
        while (true) {
            for (Partida partida : partidas) {
                Time timeA = partida.getTimeA();
                Time timeB = partida.getTimeB();
                String placar = partida.isEncerrada()
                        ? timeA.getNome() + " " + partida.getGolsA()
                                + " x " + partida.getGolsB() + " " + timeB.getNome()
                        : "Não registrada";
                String tipo = partida.isFinal() ? "Final" : "Mata-mata";

                System.out.println(
                        tipo + " | ID: " + partida.getId() + " | "
                                + timeA.getNome() + " x " + timeB.getNome()
                                + " | Placar: " + placar);
            }

            long idPartida = Leituras.lerLong(sc, "ID da partida para acessar (0 para voltar): ");
            if (idPartida == 0) {
                return;
            }

            Partida partidaSelecionada = partidas.stream()
                    .filter(partida -> partida.getId() == idPartida)
                    .findFirst()
                    .orElse(null);
            if (partidaSelecionada == null) {
                System.out.println("Não foi encontrada uma partida do mata-mata com esse ID.");
            } else {
                Menus.menuPartida(sc, partidaSelecionada);
            }
        }
    }

    public static void avancarRodadaMataMata(Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        Optional<MataMata> faseOpcional = r.getFaseEliminatoria();
        if (faseOpcional.isEmpty()) {
            System.out.println("O mata-mata ainda não foi iniciado.");
            return;
        }

        MataMata fase = faseOpcional.get();
        if (fase.isConcluida()) {
            System.out.println("O mata-mata já terminou. Campeão: "
                    + fase.getCampeao().orElseThrow().getNome() + ".");
            return;
        }

        try {
            fase.avancarRodada();
            if (fase.isConcluida()) {
                System.out.println("Mata-mata concluído. Campeão: "
                        + fase.getCampeao().orElseThrow().getNome() + ".");
            } else {
                System.out.println("Rodada " + fase.getRodadaAtual() + " iniciada.");
            }
        } catch (RachaException e) {
            System.out.println("Não foi possível avançar a rodada: " + e.getMessage());
        }
    }

    public static void verEstadoMataMata(Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        Optional<MataMata> faseOpcional = r.getFaseEliminatoria();
        if (faseOpcional.isEmpty()) {
            System.out.println("O mata-mata ainda não foi iniciado.");
            return;
        }

        MataMata fase = faseOpcional.get();
        System.out.println("=====Chave do mata-mata | Rodada atual: "
                + fase.getRodadaAtual() + "=====");
        for (Partida partida : fase.getPartidas()) {
            exibirPartida(partida);
        }

        fase.getCampeao().ifPresent(campeao ->
                System.out.println("Campeão: " + campeao.getNome()));
    }

    public static void finalizarRacha(Racha r) {
        if (r == null) {
            System.out.println("Racha inválido.");
            return;
        }

        try {
            r.finalizar();
            System.out.println("Racha finalizado com sucesso.");
        } catch (RachaException e) {
            System.out.println("Não foi possível finalizar o racha: " + e.getMessage());
        }
    }

    private static void exibirJogadoresDaPartida(Partida partida, Time time) {
        System.out.println("=====Jogadores do " + time.getNome() + "=====");
        for (Jogador jogador : time.getJogadores()) {
            OptionalInt gols = partida.getGolsDoJogador(jogador);
            String golsTexto = gols.isPresent()
                    ? Integer.toString(gols.getAsInt())
                    : "Não registrado";
            Posicao posicao = time.getPosicao(jogador);

            System.out.println(
                    jogador.getNome()
                            + " | Gols: " + golsTexto
                            + " | Posição: " + (posicao == null ? "Não informada" : posicao));
        }
    }

}
