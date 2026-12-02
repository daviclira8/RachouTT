package jogador.estatisticas;
import java.util.List;

import jogador.Jogador;
import racha.RachaException;

import java.util.ArrayList;
public class LiderEstatistica {
    private final TipoEstatistica tipo;
    private final List<Jogador> jogadores;
    private final double valor;

    public LiderEstatistica(TipoEstatistica tipo, List<Jogador> jogadores, double valor){
        
        validarDados(tipo, jogadores, valor);
        
        this.tipo = tipo;
        this.jogadores = List.copyOf(jogadores);
        this.valor = valor;
    }

    private void validarDados(TipoEstatistica tipo, List<Jogador> jogadores, double valor){
        if(tipo == null){
            throw new RachaException("Insira uma estatistica para ser verificada");
        }if(jogadores == null){
            throw new RachaException("A lista está nula.");
        }for(Jogador j : jogadores){
            if(j == null){
                throw new RachaException("A lista contém jogadores nulos.");
            }
        } if (valor < 0 || !Double.isFinite(valor)) {
            throw new RachaException("Valor estatístico inválido.");
        }
    }

    public boolean temLider(){
        if(jogadores.isEmpty()){
            return false;
        }else {
            return true;
        }
    }

    public TipoEstatistica getTipo() {
        return tipo;
    }
    public List<Jogador> getJogadores() {
        return jogadores;
    }
    public double getValor() {
        return valor;
    }



    
}
