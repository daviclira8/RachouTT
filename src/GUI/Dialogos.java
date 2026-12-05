package GUI;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class Dialogos {
    private Dialogos() {
    }

    public static void mostrarErro(Component componente, Throwable erro) {
        String mensagem = erro.getMessage();
        if (mensagem == null || mensagem.trim().isEmpty()) {
            mensagem = erro.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(
                componente,
                mensagem,
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
