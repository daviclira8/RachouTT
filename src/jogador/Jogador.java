package jogador;

import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.NotaInvalidaException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Jogador implements Pagavel, Avaliavel {

    private final long id;
    private final String nome;
    private final List<Double> historicoNotas;
    private final EstatisticaJogador estatisticas;
    private Posicao posicao;

    public Jogador(long id, String nome, Posicao posicao, double notaInicial) throws CadastroInvalidoException{
        if(nome == null || nome.trim().isEmpty()){
            throw new CadastroInvalidoException("Nome");
        }
        if (posicao == null){
            throw new CadastroInvalidoException("Posição");
        }
        validarNota(notaInicial); //pode lançar NotaInvalidaException

        this.id = id;
        this.nome = nome;
        this.posicao = posicao;
        this.historicoNotas = new ArrayList<>();
        this.historicoNotas.add(notaInicial);
        this.estatisticas = new EstatisticaJogador();
    }

    public Jogador(long id, String nome, Posicao posicao) throws CadastroInvalidoException{
        //Construtor caso o jogador não possua nota inicial
        if(nome == null || nome.trim().isEmpty()){
            throw new CadastroInvalidoException("Nome");
        }
        if (posicao == null){
            throw new CadastroInvalidoException("Posição");
        }

        this.id = id;
        this.nome = nome;
        this.posicao = posicao;
        this.historicoNotas = new ArrayList<>();
        this.estatisticas = new EstatisticaJogador();
    }
    public String getNome() {
        return nome;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public EstatisticaJogador getEstatisticas() {
        return estatisticas;
    }

    protected void validarNota(double nota) throws NotaInvalidaException{
        if(nota < 0.0 || nota > 10.0){
            throw new NotaInvalidaException(nota);
        }
    }

    @Override
    public double getNotaGeral(){
        double soma = 0.0;
        if(this.historicoNotas.size() == 0){
            return 0.0;
        }

        for(double nota : historicoNotas){
            soma+= nota;
        }
        return (soma/historicoNotas.size());
    }

    @Override
    public double calcularValorAPagar(double custoPorPessoa) throws IllegalArgumentException{
        if(custoPorPessoa < 0.0){
            throw new IllegalArgumentException("Valor negativo inserido");
        }

        if(this.posicao == Posicao.goleiro) return 0.0;
        else return custoPorPessoa;
    }

    @Override
    public void addNota(double nota){
        validarNota(nota);
        this.historicoNotas.add(nota);
    }

    @Override
    public boolean isIsento(){
        return !this.posicao.isLinha();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Jogador jogador = (Jogador) o;
        return id == jogador.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Jogador{\n" +
                "id=" + id +
                "\nnome=" + nome +
                "\nestatisticas=" + estatisticas +
                "\nposicao=" + posicao +
                "\n}";
    }
}

//falta somente implementar as alterações nas estatísticas após a escrita desta