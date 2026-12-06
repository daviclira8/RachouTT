package racha;
import jogador.Jogador;
import jogador.Time;
import sorteio.EstrategiaSorteio;
import sorteio.SorteioInvalidoException;
import fases.FaseDeGrupos;
import fases.MataMata;
import fases.Partida;
import jogador.JogadorNaoConfirmadoException;
import jogador.Posicao;

import java.io.Serializable;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;

public class Racha implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id; //const
    private LocalDate data; //const
    private String local; //const
    private BigDecimal custoTotal; //const
    private int qtdTimes; //const
    private StatusRacha status;
    private Set<Jogador> confirmados;
    private Map<Jogador, Posicao> posicoesConfirmadas;
    private List<Time> times;
    private FaseDeGrupos faseDeGrupos;
    private MataMata faseEliminatoria;

    public Racha(Long id, LocalDate data, String local, BigDecimal custoTotal, int qtdTimes){
        
        validarDados(id, data, local, custoTotal, qtdTimes);
        
        this.id = id;
        this.data = data;
        this.local = local;
        this.custoTotal = custoTotal;
        this.qtdTimes = qtdTimes;
        this.status = StatusRacha.ABERTO;
        this.confirmados = new HashSet<>();
        this.times = new ArrayList<>();
        this.posicoesConfirmadas = new HashMap<>();
        this.faseDeGrupos = null;
        this.faseEliminatoria = null;

    }

    private void validarDados(Long id, LocalDate data, String local, BigDecimal custoTotal, int qtdTimes){
        if(qtdTimes < 2){
            throw new RachaException("Quantidade de times inválida."); 
        }    
        if(local == null || local.isBlank()){
            throw new RachaException("Local inválido.");
        }
        if(id == null || id < 1){
            throw new RachaException("ID do racha inválido");
        }
        if(data == null){
            throw new RachaException("A data do racha deve ser informada.");
        }
        if(custoTotal == null || custoTotal.compareTo(BigDecimal.ZERO) < 0){
            throw new RachaException("O custo total do racha é inválido");
        }

    }

    public Long getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public String getLocal() {
        return local;
    }

    public BigDecimal getCustoTotal() {
        return custoTotal;
    }

    public int getQtdTimes() {
        return qtdTimes;
    }

    public StatusRacha getStatus() {
        return status;
    }

    public Set<Jogador> getConfirmados(){
        return Set.copyOf(confirmados);
    }

    public Map<Jogador, Posicao> getPosicoesConfirmadas(){
        return Map.copyOf(posicoesConfirmadas);
    }
    
    public List<Time> getTimes(){
        return List.copyOf(times);
    }

    public Optional<FaseDeGrupos> getFaseDeGrupos() {
        return Optional.ofNullable(faseDeGrupos);
    }

    public Optional<MataMata> getFaseEliminatoria() {
        return Optional.ofNullable(faseEliminatoria);
    }

    public void confirmarPresenca(Jogador j, Posicao posicao){
        if(j == null){
            throw new RachaException("Jogador nulo");
        }
        if(posicao == null){
            throw new RachaException("A posição deve ser informada.");
        }
        if(!status.permiteConfirmacao()){
            throw new RachaException("O racha não permite alterações nas confirmações.");
        }
        boolean adicionado = confirmados.add(j);
        if(!adicionado){
            throw new RachaException("O jogador já está confirmado");
        }
        posicoesConfirmadas.put(j, posicao);
        j.setConfirmado(true);
    }

    public void removerConfirmacao(Jogador j){
        if(j == null){
            throw new RachaException("Jogador nulo");
        }
        if(!status.permiteConfirmacao()){
            throw new RachaException("O racha não permite alterações nas confirmações.");
        }
        boolean removido = confirmados.remove(j);
        if(!removido){
            throw new JogadorNaoConfirmadoException(j.getId(), "O jogador não está confirmado"); 
        }
        posicoesConfirmadas.remove(j);
        j.setConfirmado(false);
    }

    public BigDecimal getCustoPorPessoa(){
        int qtdDeJogadoresLinha = 0;

        for(Jogador j : confirmados){
            Posicao posicao = posicoesConfirmadas.get(j);
            if (posicao.isLinha()) {
                qtdDeJogadoresLinha++;
            }
        }
        if(qtdDeJogadoresLinha == 0){
            throw new RachaException("Não temos nenhum jogador de linha confirmado");
        }

        BigDecimal divisor = BigDecimal.valueOf(qtdDeJogadoresLinha);

        BigDecimal custoPorPessoa = custoTotal.divide(divisor, 2, RoundingMode.HALF_UP);
        
        return custoPorPessoa;
    }

    public Map<Jogador, BigDecimal> calcularPagamentos(){
        Map<Jogador, BigDecimal> pagamentos = new HashMap<>();
        BigDecimal custoPorPessoa = getCustoPorPessoa();
        
        for(Jogador j : confirmados){
            Posicao posicao = posicoesConfirmadas.get(j);
            
            if(posicao.isLinha()){
                pagamentos.put(j, custoPorPessoa);
            }else {
                pagamentos.put(j, BigDecimal.ZERO);
            }
        }
        return pagamentos;
    }

    public void sortearTimes(EstrategiaSorteio e, List<String> nomesTimes) {
        if (e == null) {
            throw new RachaException("Estratégia de sorteio inválida.");
        }
        if (status != StatusRacha.ABERTO) {
            throw new RachaException("O racha não está aberto para sorteio.");
        }
        
        int minimoPorTime = 2;
        int minimoNecessario = qtdTimes * minimoPorTime;

        if(confirmados.size() < minimoNecessario){
            throw new SorteioInvalidoException(minimoNecessario, "Quantidade insuficiente de jogadores confirmados");
        }
        
        
        this.times = e.sortear(Map.copyOf(posicoesConfirmadas), qtdTimes, nomesTimes);

        this.status = StatusRacha.TIMES_SORTEADOS;
    }

    public void iniciarFaseDeGrupos(int timesPorGrupo, int classificadosPorGrupo, boolean turnoEReturno) {

        if (status != StatusRacha.TIMES_SORTEADOS) {
            throw new RachaException("Os times precisam ser sorteados primeiro.");
        }

        if (timesPorGrupo < 2 || timesPorGrupo > times.size()
                || times.size() % timesPorGrupo != 0
                || times.size() / timesPorGrupo > 12) {
            throw new RachaException("Quantidade de times por grupo inválida.");
        }

        if (classificadosPorGrupo < 1 || classificadosPorGrupo > timesPorGrupo) {
            throw new RachaException("Quantidade de classificados inválida.");
        }

        int totalClassificados = (times.size() / timesPorGrupo) * classificadosPorGrupo;
        if ((totalClassificados & (totalClassificados - 1)) != 0) {
            throw new RachaException("O total de classificados deve ser uma potência de 2 para formar o mata-mata.");
        }

        FaseDeGrupos novaFase = new FaseDeGrupos(
                List.copyOf(times), timesPorGrupo, classificadosPorGrupo, turnoEReturno);

        novaFase.gerarPartidas();

        this.faseDeGrupos = novaFase;

        this.status = StatusRacha.FASE_DE_GRUPOS;
    }

    public void iniciarEliminatorias() {

        if (status != StatusRacha.FASE_DE_GRUPOS) {
            throw new RachaException("O racha não está na fase de grupos.");
        }

        if (faseDeGrupos == null || !faseDeGrupos.isConcluida()) {
            throw new RachaException("A fase de grupos ainda não terminou.");
        }

        List<Time> classificados = faseDeGrupos.getClassificados();

        if (classificados.size() < 2) {
            throw new RachaException("Quantidade insuficiente de times classificados.");
        }

        MataMata novaFase = new MataMata(List.copyOf(classificados));

        novaFase.gerarPartidas();

        this.faseEliminatoria = novaFase;

        this.status = StatusRacha.ELIMINATORIAS;
    }

    public List<Partida> getPartidas() {
        //Retorna todas as partidas que aconteceram no racha.
        List<Partida> partidas = new ArrayList<>();

        if (faseDeGrupos != null) {
            partidas.addAll(faseDeGrupos.getPartidas());
        }

        if (faseEliminatoria != null) {
            partidas.addAll(faseEliminatoria.getPartidas());
        }

        return List.copyOf(partidas);
    }

    public Optional<Time> getCampeao() {
        if (faseEliminatoria == null) {
            return Optional.empty();
        }
        return faseEliminatoria.getCampeao();
    }

    public void finalizar() {

        if (status != StatusRacha.ELIMINATORIAS) {
            throw new RachaException("O racha não está na fase eliminatória.");
        }

        if (faseEliminatoria == null || !faseEliminatoria.isConcluida()) {
        throw new RachaException("A fase eliminatória ainda não terminou.");
        }

        if (getCampeao().isEmpty()) {
            throw new RachaException("O racha ainda não possui um campeão.");
        }

        this.status = StatusRacha.FINALIZADO;
    }

}   