import jogador.*;
import jogador.estatisticas.EstatisticaJogador;
import jogador.estatisticas.NotaInvalidaException;
import racha.GerenciadorRachas;
import CLI.*;
import java.util.Optional;
import java.util.Scanner;

import exceptions.OpcaoInvalidaException;

import java.util.ArrayList;
import java.util.List;
public class Main{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        JogadoresCadastrados jc = new JogadoresCadastrados();
        GerenciadorRachas gc = new GerenciadorRachas(jc);
        Menus.menuPrincipal(sc, jc, gc);
        sc.close();
    }
}