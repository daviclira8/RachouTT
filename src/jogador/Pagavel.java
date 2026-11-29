package jogador;
public interface Pagavel {

    public double calcularValorAPagar(double custoPorPessoa) throws IllegalArgumentException;

    public boolean isIsento();
}
