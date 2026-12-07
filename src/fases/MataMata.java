package fases;

import jogador.Time;
import racha.TorneioInvalidoException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MataMata extends Fase {
    private static final long serialVersionUID = 1L;

    private final List<Partida> partidas;
    private List<Time> participantesAtuais;
    private Time campeao;
    private int rodadaAtual;
    private int inicioRodadaAtual;
    private int fimRodadaAtual;

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (partidas != null) {
            for (Partida partida : partidas) {
                partida.marcarComoMataMata();
            }
        }
    }

    public MataMata(List<Time> classificados) {
        if (classificados == null || classificados.size() < 2
                || (classificados.size() & (classificados.size() - 1)) != 0) {
            throw new TorneioInvalidoException("O mata-mata exige uma quantidade de times potência de 2 (mínimo 2).");
        }
        this.participantesAtuais = classificados;
        this.partidas = new ArrayList<>(classificados.size() - 1);
    }

    public int getRodadaAtual() {
        return rodadaAtual;
    }

    @Override
    public void gerarPartidas() {
        if (!partidas.isEmpty()) {
            throw new TorneioInvalidoException("As partidas do mata-mata já foram geradas.");
        }
        this.rodadaAtual = 1;
        criarRodada(participantesAtuais);
        this.participantesAtuais = null;
    }

    private void criarRodada(List<Time> participantes) {
        this.inicioRodadaAtual = partidas.size();
        boolean ehFinal = participantes.size() == 2;

        for (int i = 0; i < participantes.size(); i += 2) {
            partidas.add(new Partida(participantes.get(i), participantes.get(i + 1), ehFinal, true));
        }

        this.fimRodadaAtual = partidas.size();
    }

    public void avancarRodada() {
        atualizarCampeaoSeFinalEncerrada();
        if (campeao != null) {
            throw new TorneioInvalidoException("O mata-mata já foi finalizado.");
        }
        if (inicioRodadaAtual >= fimRodadaAtual || !rodadaAtualConcluida()) {
            throw new TorneioInvalidoException("A rodada atual ainda não foi concluída.");
        }

        int qtdJogos = fimRodadaAtual - inicioRodadaAtual;
        List<Time> vencedores = new ArrayList<>(qtdJogos);

        for (int i = inicioRodadaAtual; i < fimRodadaAtual; i++) {
            vencedores.add(partidas.get(i).getVencedor()
                    .orElseThrow(() -> new TorneioInvalidoException("Partida sem vencedor definido.")));
        }

        if (vencedores.size() == 1) {
            this.campeao = vencedores.get(0);
            return;
        }

        this.rodadaAtual++;
        criarRodada(vencedores);
    }

    private boolean rodadaAtualConcluida() {
        for (int i = inicioRodadaAtual; i < fimRodadaAtual; i++) {
            if (!partidas.get(i).isEncerrada()) {
                return false;
            }
        }
        return true;
    }

    private void atualizarCampeaoSeFinalEncerrada() {
        if (campeao == null && (fimRodadaAtual - inicioRodadaAtual) == 1) {
            Partida possivelFinal = partidas.get(inicioRodadaAtual);
            if (possivelFinal.isEncerrada()) {
                this.campeao = possivelFinal.getVencedor().orElse(null);
            }
        }
    }

    @Override
    public boolean isConcluida() {
        atualizarCampeaoSeFinalEncerrada();
        return campeao != null;
    }

    @Override
    public List<Partida> getPartidas() {
        return Collections.unmodifiableList(partidas);
    }

    @Override
    public List<Time> getClassificados() {
        atualizarCampeaoSeFinalEncerrada();
        return campeao != null ? List.of(campeao) : Collections.emptyList();
    }

    public Optional<Time> getCampeao() {
        atualizarCampeaoSeFinalEncerrada();
        return Optional.ofNullable(campeao);
    }
}
