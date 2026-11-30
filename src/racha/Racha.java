package racha;
import jogador.Jogador;
import jogador.Time;
import sorteio.EstrategiaSorteio;
import sorteio.SorteioInvalidoException;
import fases.FaseDeGrupos;
import fases.PartidaEliminatoria;
import jogador.JogadorNaoConfirmadoException;
import jogador.Posicao;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.math.RoundingMode;
import java.util.Map;
import java.util.HashMap;

public class Racha {
    private Long id;
    private LocalDate data;
    private String local;
    private BigDecimal custoTotal;
    private int qtdTimes;
    private StatusRacha status;
    private Set<Jogador> confirmados;
    private Map<Jogador, Posicao> posicoesConfirmadas;
    private List<Time> times;
    private FaseDeGrupos faseDeGrupos;
    private PartidaEliminatoria faseEliminatoria;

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
    
    public List<Time> getTimes(){
        return List.copyOf(times);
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
    }

    public void remmoverConfirmacao(Jogador j){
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

    public void sortearTimes(EstrategiaSorteio e) {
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
        
        
        this.times = e.sortear(Map.copyOf(posicoesConfirmadas), qtdTimes);

        this.status = StatusRacha.TIMES_SORTEADOS;
    }

    public void iniciarFaseDeGrupos(int timesPorGrupo, int classificadosPorGrupo){
        

    }

}   