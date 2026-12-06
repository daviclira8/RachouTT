package jogador;

import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.NotaInvalidaException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Jogador implements Pagavel, Avaliavel, Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final String nome;
    private final List<Double> historicoNotasNoGol = new ArrayList<>();
    private final List<Double> historicoNotasNaLinha = new ArrayList<>();
    private final EstatisticaJogador estatisticas;
    private Posicao posicao;
    private boolean confirmado = false;

    public Jogador(long id, String nome, Posicao posicao, double notaInicial) throws CadastroInvalidoException{
        validarNomeEPosicao(nome, posicao);

        validarNota(notaInicial); //pode lançar @NotaInvalidaException

        this.id = id;
        this.nome = nome;
        this.posicao = posicao;
        if(posicao.isLinha()){
            this.historicoNotasNaLinha.add(notaInicial);

        }
        else{
            this.historicoNotasNoGol.add(notaInicial);

        }
        this.estatisticas = new EstatisticaJogador();
    }

    /**
     * Construtor utilizado para restaurar um jogador com histórico completo de notas e estatísticas.
     */
    public Jogador(long id, String nome, Posicao posicao,
                   List<Double> historicoNotasNaLinha,
                   List<Double> historicoNotasNoGol,
                   EstatisticaJogador estatisticas) throws CadastroInvalidoException {
        validarNomeEPosicao(nome, posicao);

        this.id = id;
        this.nome = nome;
        this.posicao = posicao;
        adicionarNotasValidadas(historicoNotasNaLinha, this.historicoNotasNaLinha, "Nota na linha");
        adicionarNotasValidadas(historicoNotasNoGol, this.historicoNotasNoGol, "Nota no gol");
        this.estatisticas = estatisticas != null ? estatisticas : new EstatisticaJogador();
    }

    private void validarNomeEPosicao(String nome, Posicao posicao) throws CadastroInvalidoException {
        if (nome == null || !nome.matches("\\p{L}+( \\p{L}+)*")) {
            throw new CadastroInvalidoException("Nome");
        }
        if (posicao == null){
            throw new CadastroInvalidoException("Posição");
        }
    }

    public static void adicionarNotasValidadas(List<Double> origem, List<Double> destino, String campoErro) {
        if (origem == null) {
            return;
        }
        for (Double nota : origem) {
            if (nota == null) {
                throw new CadastroInvalidoException(campoErro);
            }
            validarNota(nota);
            destino.add(nota);
        }
    }

    public String getNome() {
        return nome;
    }

    
    public Posicao getPosicao() {
        return posicao;
    }

    public EstatisticaJogador getEstatisticas() {
        return this.estatisticas;
    }

    public List<Double> getHistoricoNotasNoGol() {
        return List.copyOf(this.historicoNotasNoGol);
    }

    public List<Double> getHistoricoNotasNaLinha() {
        return List.copyOf(this.historicoNotasNaLinha);
    }

    public long getId(){
        return this.id;
    }

    public static void validarNota(double nota) throws NotaInvalidaException{
        if(!Double.isFinite(nota) || nota < 0.0 || nota > 10.0){
            throw new NotaInvalidaException(nota);
        }
    }

    @Override
    public double getNotaGeral(Posicao posicao){
        double soma = 0.0;
        if(posicao.isLinha()){
            if(this.historicoNotasNaLinha.isEmpty()){
                return 0.0;
            }

            for(double nota : this.historicoNotasNaLinha){
                soma+= nota;
            }
            return (soma / this.historicoNotasNaLinha.size());
        }
        else{
            if(this.historicoNotasNoGol.isEmpty()){
                return 0.0;
            }

            for(double nota : this.historicoNotasNoGol){
                soma+= nota;
            }
            return (soma / this.historicoNotasNoGol.size());
        }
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
        if(this.posicao.isLinha()){
            this.historicoNotasNaLinha.add(nota);
        }
        else this.historicoNotasNoGol.add(nota);
    }

    public void trocarPosicao(Posicao posicao){
        if(posicao == null){
            throw new CadastroInvalidoException("Posição nula");
        }
        else{
            this.posicao = posicao;
        }
    }

    @Override
    public boolean isIsento(){
        return !this.posicao.isLinha();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || this.getClass() != o.getClass()) return false;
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
                "\nestatisticas=" + this.estatisticas.toString() +
                "\nposicao=" + posicao +
                "\n}";
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public void setConfirmado(boolean confirmado) {
        this.confirmado = confirmado;
    }
}