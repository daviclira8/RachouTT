package persistencia;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class PersistenciaEstado {
    private PersistenciaEstado() {
    }

    public static EstadoAplicacao carregar(Path arquivo) throws IOException, ClassNotFoundException {
        if (!Files.exists(arquivo)) {
            return new EstadoAplicacao();
        }

        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(arquivo))) {
            Object estado = in.readObject();
            if (!(estado instanceof EstadoAplicacao)) {
                throw new InvalidObjectException("O arquivo não contém um estado válido do RachouTT.");
            }
            return (EstadoAplicacao) estado;
        }
    }

    public static void resetar(Path arquivo) throws IOException {
        Files.deleteIfExists(arquivo);
    }

    public static void salvar(EstadoAplicacao estado, Path arquivo) throws IOException {
        Path destino = arquivo.toAbsolutePath();
        Path diretorio = destino.getParent();
        Files.createDirectories(diretorio);
        Path temporario = Files.createTempFile(diretorio, "rachoutt-", ".tmp");

        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporario))) {
                out.writeObject(estado);
            }

            try {
                Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporario);
            } catch (IOException erroLimpeza) {
                e.addSuppressed(erroLimpeza);
            }
            throw e;
        }
    }
}
