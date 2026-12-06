package jogador;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import racha.RachaException;

import java.util.ArrayList;
public class Time implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private final List<Jogador> jogadores = new ArrayList<>();
    private final Map<Jogador, Posicao> posicoes;
    private int pontos = 0;
    private int vitorias = 0;
    private int empates = 0;
    private int golsPro = 0;
    private int golsContra = 0;

    public int getSaldo(){
        return (this.golsPro - this.golsContra);
    }

    public int getPontos(){
        return this.pontos;
    }

    public int getVitorias() {
        return this.vitorias;
    }

    public int getEmpates() {
        return this.empates;
    }

    public double getNotaMedia() throws RachaException{
        double nota = 0.0;
        if(this.jogadores.isEmpty()) throw new RachaException("O time informado não possui nenhum jogador");
        for(Jogador j : this.jogadores){
            nota += j.getNotaGeral(j.getPosicao());
        }
        return nota/this.jogadores.size();
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }

    public Posicao getPosicao(Jogador jogador) {
        return posicoes.get(jogador);
    }

    public Time(String nome){
        validarDados(nome);
        this.nome = nome;
        this.posicoes = new HashMap<>();
    }

    public void validarDados(String nome){
        if(nome == null || nome.isBlank()){
            throw new RachaException("Nome do time inválido");
        }
    }

    public void adicionarJogador(Jogador j, Posicao posicao){
        if(j == null){
            throw new RachaException("Jogador nulo.");
        }
        if(posicao == null){
            throw new RachaException("Posição Nula.");
        }
        if(jogadores.contains(j)){
            throw new RachaException("O jogador já pertence ao time.");
        }
        jogadores.add(j);
        posicoes.put(j, posicao);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        validarDados(nome);
        this.nome = nome;
    }

    public List<Jogador> getGoleiros(){
        List<Jogador> goleiros = new ArrayList<>();

        for(Jogador j : jogadores){
            Posicao posicao = posicoes.get(j);
            if(!posicao.isLinha()){
                goleiros.add(j);
            }
        }
        return goleiros;
    }

    public double getSomaNotas(){
        double soma = 0.0;
        for(Jogador j : jogadores){
            Posicao posicao = posicoes.get(j);
           
            soma += j.getNotaGeral(posicao); 
        }
        return soma;
    }

    public Escalacao sugerirEscalacao() {

        Jogador goleiro = null;
        List<Jogador> linha = new ArrayList<>();

        double maiorNota = -1.0;
        double nota = -2;
        for (Jogador j : jogadores) {

            Posicao posicao = posicoes.get(j);

            if (!posicao.isLinha()) {

                nota = j.getNotaGeral(posicao);

                if (nota > maiorNota) {
                    goleiro = j;
                    maiorNota = nota;
                }
                else {
                    linha.add(j);
                }
            }

        }
        return new Escalacao(goleiro, linha, posicoes);
    }

    public void registrarJogo(int golsFeitos, int golsSofridos) {
        if (golsFeitos < 0 || golsSofridos < 0) {
            throw new RachaException("Gols não podem ser negativos.");
        }
        this.golsPro += golsFeitos;
        this.golsContra += golsSofridos;
        if (golsFeitos > golsSofridos) {
            this.vitorias++;
            this.pontos += 3;
        } else if (golsFeitos == golsSofridos) {
            this.empates++;
            this.pontos += 1;
        }
    }
}
