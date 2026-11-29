package racha;

import jogador.Jogador;
import jogador.Posicao;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;

public class GerenciadorRachas {

    private final List<Racha> rachas;
    private long proximoId;
    //Inicializa o gerenciador 
    public GerenciadorRachas() {
        this.rachas = new ArrayList<>();
        this.proximoId = 1;
    }
    // Retorna uma copia da lista de rachas.
    public List<Racha> getRachas() {
        return List.copyOf(rachas);
    }
    //Cria, armazena e retorna um novo racha. 
    public Racha criarRacha(LocalDate data, String local, BigDecimal custoTotal, int qtdTimes) {

        Racha novoRacha = new Racha(
            proximoId, data, local, custoTotal, qtdTimes
        );

        rachas.add(novoRacha);
        proximoId++;

        return novoRacha;
    }
    // Busca um racha pelo ID
    public Racha buscarRacha(Long rachaId) {

        if (rachaId == null) {
            throw new RachaException("ID do racha inválido.");
        }

        for (Racha r : rachas) {
            if (r.getId().equals(rachaId)) {
                return r;
            }
        }

        throw new RachaException("Racha não encontrado.");
    }
    //Localiza o racha e delega confirmação
    public void confirmarPresenca(Long rachaId, Jogador jogador, Posicao posicao) {

        Racha racha = buscarRacha(rachaId);

        racha.confirmarPresenca(jogador, posicao);
    }
    //Encontra o racha mais próximo da data atual que não esteja finalizado
    public Optional<Racha> getProximoRacha() {

        LocalDate hoje = LocalDate.now();
        Racha proximoRacha = null;

        for (Racha r : rachas) {

            if (r.getData().isBefore(hoje)) {
                continue;
            }

            if (r.getStatus() == StatusRacha.FINALIZADO) {
                continue;
            }

            if (proximoRacha == null ||
                r.getData().isBefore(proximoRacha.getData())) {

                proximoRacha = r;
            }
        }

        return Optional.ofNullable(proximoRacha);
    }
}