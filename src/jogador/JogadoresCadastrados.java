package jogador;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import jogador.estatisticas.EstatisticaJogador;

public class JogadoresCadastrados implements Serializable {
    private static final long serialVersionUID = 1L;

    //note que somente uma classe dessas deve ser instanciada por cliente
    //cada cliente deve possuir seu próprio Mapa
    //Futuramente essa classe possuirá o feat de conexão com um banco de dados

    private long id = 1L;
    private final Map<Long, Jogador> jogadores = new HashMap<>();

    public String validarNomeDisponivel(String nome) {
        if (nome == null) {
            throw new CadastroInvalidoException("Nome");
        }

        String nomeLimpo = nome.trim();
        if (!nomeLimpo.matches("\\p{L}+( \\p{L}+)*")) {
            throw new CadastroInvalidoException("Nome");
        }

        boolean jaCadastrado = this.jogadores.values().stream()
                .anyMatch(j -> j.getNome().equalsIgnoreCase(nomeLimpo));
        if (jaCadastrado) {
            throw new CadastroInvalidoException("Jogador já cadastrado");
        }

        return nomeLimpo;
    }

    public void cadastrarJogador(String nome, Posicao posicao, double notaInicial) throws CadastroInvalidoException{
        String nomeLimpo = validarNomeDisponivel(nome);
        Jogador jogador = new Jogador(this.id, nomeLimpo, posicao, notaInicial);
        this.jogadores.put(this.id, jogador);
        this.id++;
    }

    public void cadastrarJogador(String nome, Posicao posicao,
                   List<Double> historicoNotasNaLinha,
                   List<Double> historicoNotasNoGol,
                   EstatisticaJogador estatisticas){
        String nomeLimpo = validarNomeDisponivel(nome);
        Jogador jogador = new Jogador(this.id, nomeLimpo, posicao, historicoNotasNaLinha, historicoNotasNoGol, estatisticas);
        this.jogadores.put(this.id, jogador);
        this.id++;
    }
    
    public void removerJogador(long id) {
        if (this.jogadores.remove(id) == null) {
            throw new NoSuchElementException("Jogador não encontrado com o ID: " + id);
        }
    }

    public Optional<Jogador> buscarJogador(long id) {
        return Optional.ofNullable(this.jogadores.get(id));
    }

    public List<Jogador> listarJogadores() {
        return List.copyOf(this.jogadores.values());
    }

}
