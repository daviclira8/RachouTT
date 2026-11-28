package jogador;

import racha.RachaException;

public class CadastroInvalidoException  extends RachaException{
    private String campoErro;

    public CadastroInvalidoException(String campoErro){
        this.campoErro = campoErro;
        super("Campo inválido no cadastro: " + campoErro);
    }

    public String getCampoErro() {
        return campoErro;
    }
}
//Acho melhor essa ser uma exceção checkada, apesar da uml dizer outra coisa.