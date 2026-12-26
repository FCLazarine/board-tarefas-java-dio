package br.com.fernando.board;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Le e grava os boards em disco, tratando o arquivo como entrada nao confiavel. */
final class Armazenamento {
    /** Somente as classes que um boards.dat legitimo contem; qualquer outra e recusada. */
    private static final String CLASSES_PERMITIDAS = String.join(";",
            Board.class.getName(), Card.class.getName(), Card.Status.class.getName(),
            "java.util.ArrayList", "java.time.Ser", "java.time.LocalDateTime",
            "java.lang.Object", "java.lang.Enum", "java.lang.String", "!*");

    private final Path arquivo;

    Armazenamento(Path arquivo) { this.arquivo = arquivo.toAbsolutePath(); }

    List<Board> carregar() throws IOException {
        if (!Files.exists(arquivo)) return new ArrayList<>();
        // Cada elemento ocupa ao menos 1 byte, entao nenhuma lista legitima excede o tamanho do arquivo.
        // Isso impede que um arquivo pequeno declare uma lista enorme e esgote a memoria.
        ObjectInputFilter filtro = ObjectInputFilter.Config.createFilter(
                "maxdepth=20;maxarray=" + Files.size(arquivo) + ";" + CLASSES_PERMITIDAS);
        try (ObjectInputStream stream = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(arquivo)))) {
            stream.setObjectInputFilter(filtro);
            return validar(stream.readObject());
        } catch (ClassNotFoundException | RuntimeException e) {
            throw new IOException("conteudo invalido ou nao permitido", e);
        }
    }

    private static List<Board> validar(Object conteudo) throws IOException {
        if (!(conteudo instanceof List<?> lista)) throw new InvalidObjectException("formato inesperado");
        List<Board> boards = new ArrayList<>();
        for (Object item : lista) {
            if (!(item instanceof Board board) || !board.integro())
                throw new InvalidObjectException("board corrompido");
            boards.add(board);
        }
        return boards;
    }

    /** Grava em arquivo temporario e so entao substitui o original, que nunca fica pela metade. */
    void salvar(List<Board> boards) throws IOException {
        Path temporario = Files.createTempFile(arquivo.getParent(), "boards", ".tmp");
        try {
            try (ObjectOutputStream stream = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporario)))) {
                stream.writeObject(new ArrayList<>(boards));
            }
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }
}
