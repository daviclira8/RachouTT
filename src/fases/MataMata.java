package fases;

import jogador.Time;
import racha.TorneioInvalidoException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MataMata extends Fase {

    private final List<Time> timesIniciais;
    private int rodadaAtual;
    private final List<PartidaEliminatoria> partidasRodadaAtual = new ArrayList<>();
    private Time timeComBye;
    private Time campeao;
    private Time vice;

    public MataMata(List<Time> classificados) {
        if (classificados == null || classificados.size() < 2) {
            throw new TorneioInvalidoException("Quantidade insuficiente de times para o mata-mata.");
        }
        this.timesIniciais = List.copyOf(classificados);
    }

    public int getRodadaAtual() {
        return rodadaAtual;
    }

    public List<PartidaEliminatoria> getPartidasRodadaAtual() {
        return List.copyOf(partidasRodadaAtual);
    }

    @Override
    public void gerarPartidas() {
        if (!partidas.isEmpty()) {
            throw new TorneioInvalidoException("As partidas do mata-mata já foram geradas.");
        }
        this.rodadaAtual = 1;
        criarRodada(timesIniciais);
    }

    private void criarRodada(List<Time> participantes) {
        partidasRodadaAtual.clear();
        timeComBye = null;

        boolean ehFinal = participantes.size() == 2;
        int limite = participantes.size() - (participantes.size() % 2);

        for (int i = 0; i < limite; i += 2) {
            PartidaEliminatoria partida = new PartidaEliminatoria(
                    participantes.get(i),
                    participantes.get(i + 1)
            );
            partida.setEhFinal(ehFinal);
            partidasRodadaAtual.add(partida);
            partidas.add(partida);
        }

        if (participantes.size() % 2 != 0) {
            timeComBye = participantes.get(participantes.size() - 1);
        }
    }

    public void avancarRodada() {
        atualizarConclusaoSeFinalEncerrada();
        if (campeao != null) {
            throw new TorneioInvalidoException("O mata-mata já foi finalizado.");
        }
        if (partidasRodadaAtual.isEmpty() || !rodadaAtualConcluida()) {
            throw new TorneioInvalidoException("A rodada atual ainda não foi concluída.");
        }

        List<Time> vencedores = coletarVencedoresRodadaAtual();
        if (vencedores.size() == 1) {
            definirCampeaoEVice(vencedores.get(0));
            return;
        }

        rodadaAtual++;
        criarRodada(vencedores);
    }

    private boolean rodadaAtualConcluida() {
        return partidasRodadaAtual.stream().allMatch(Partida::isEncerrada);
    }

    private List<Time> coletarVencedoresRodadaAtual() {
        List<Time> vencedores = new ArrayList<>();
        for (PartidaEliminatoria partida : partidasRodadaAtual) {
            Time vencedor = partida.getVencedor()
                    .orElseThrow(() -> new TorneioInvalidoException("Partida sem vencedor definido."));
            vencedores.add(vencedor);
        }
        if (timeComBye != null) {
            vencedores.add(timeComBye);
        }
        return vencedores;
    }

    private void definirCampeaoEVice(Time vencedorFinal) {
        this.campeao = vencedorFinal;
        if (partidasRodadaAtual.size() == 1 && timeComBye == null) {
            PartidaEliminatoria finalPartida = partidasRodadaAtual.get(0);
            this.vice = finalPartida.getTimeA().equals(vencedorFinal)
                    ? finalPartida.getTimeB()
                    : finalPartida.getTimeA();
        }
    }

    private void atualizarConclusaoSeFinalEncerrada() {
        if (campeao == null && partidasRodadaAtual.size() == 1 && timeComBye == null) {
            PartidaEliminatoria possivelFinal = partidasRodadaAtual.get(0);
            if (possivelFinal.isEncerrada()) {
                possivelFinal.getVencedor().ifPresent(this::definirCampeaoEVice);
            }
        }
    }

    @Override
    public boolean isConcluida() {
        atualizarConclusaoSeFinalEncerrada();
        return campeao != null;
    }

    @Override
    public List<Time> getClassificados() {
        atualizarConclusaoSeFinalEncerrada();
        if (campeao != null) {
            return List.of(campeao);
        }
        if (!partidasRodadaAtual.isEmpty() && rodadaAtualConcluida()) {
            return List.copyOf(coletarVencedoresRodadaAtual());
        }
        return List.of();
    }

    public Optional<Time> getCampeao() {
        atualizarConclusaoSeFinalEncerrada();
        return Optional.ofNullable(campeao);
    }

    public Optional<Time> getVice() {
        atualizarConclusaoSeFinalEncerrada();
        return Optional.ofNullable(vice);
    }
}
