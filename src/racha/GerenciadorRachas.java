package racha;

import jogador.Jogador;
import jogador.JogadoresCadastrados;
import jogador.Posicao;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;

public class GerenciadorRachas implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Racha> rachas;
    private long proximoId;
    private final JogadoresCadastrados cadastro;
    //Inicializa o gerenciador 
    public GerenciadorRachas(JogadoresCadastrados cadastro) {
        if(cadastro == null){
            throw new RachaException("Cadastro de jogadores inválidos");
        }
        this.cadastro = cadastro;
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
    public void confirmarPresenca(Long rachaId, Long jogadorId, Posicao posicao) {
        //Valida o ID do jogador.
        if(jogadorId == null || jogadorId <= 0){
            throw new RachaException("ID do jogador inválido");
        }
        //Busca o racha, o qual vamos confirmar a presença.
        Racha racha = buscarRacha(rachaId);
        //Busca o jogador pelo ID, usamos orElseThrow para caso o jogador seja vazio.
        Jogador jogador = cadastro.buscarJogador(jogadorId).orElseThrow(() -> new RachaException("Jogador não encontrado"));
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