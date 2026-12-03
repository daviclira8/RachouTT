package CLI;

import java.util.Scanner;

import exceptions.OpcaoInvalidaException;

public class Leituras {
    public static int lerOpcao(int primeira, int ultima, Scanner sc) throws OpcaoInvalidaException{
        int opcao;

        try {
            System.out.print("Escolha uma opção: ");
            opcao = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new OpcaoInvalidaException("Entrada Inválida");
        }

        // Verifica se a funcionalidade existe
        if (opcao < primeira || opcao > ultima) {

            throw new OpcaoInvalidaException(
                "Essa funcionalidade não existe!"
            );
        }

        return opcao;
    }
    public static int lerInteiro(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }
    public static int lerInteiroNaoNegativo(Scanner sc, String mensagem){
        while (true) {
            int valor = lerInteiro(sc, mensagem);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("Valor inválido. Digite um número não negativo.");
        }
    }
    public static long lerLong(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }
    public static double lerDouble(Scanner sc, String mensagem){
        while (true) {
            System.out.print(mensagem);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número.");
            }
        }
    }
    
}
