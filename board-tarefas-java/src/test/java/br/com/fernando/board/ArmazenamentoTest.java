package br.com.fernando.board;

import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ArmazenamentoTest {
    @TempDir Path pasta;
    private Path arquivo;
    private Armazenamento armazenamento;

    static class Malicioso implements Serializable {
        private static final long serialVersionUID = 1L;
        static boolean executou;
        private void readObject(ObjectInputStream in) { executou = true; }
    }

    @BeforeEach void preparar() {
        arquivo = pasta.resolve("boards.dat");
        armazenamento = new Armazenamento(arquivo);
        Malicioso.executou = false;
    }

    private byte[] gravar(Object conteudo) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(arquivo))) { out.writeObject(conteudo); }
        return Files.readAllBytes(arquivo);
    }

    private void assertRecusadoEMantido() throws IOException {
        byte[] antes = Files.readAllBytes(arquivo);
        assertThrows(IOException.class, armazenamento::carregar);
        assertArrayEquals(antes, Files.readAllBytes(arquivo));
    }

    @Test void semArquivoComecaVazio() throws IOException {
        assertTrue(armazenamento.carregar().isEmpty());
    }

    @Test void salvaERecuperaTudo() throws IOException {
        Board board = new Board(7, "Ação");
        Card card = board.criarCard("Maven", "aprender");
        card.avancar();
        card.bloquear("espera");
        armazenamento.salvar(List.of(new Board(1, "Vazio"), board));

        List<Board> lidos = armazenamento.carregar();
        assertEquals(2, lidos.size());
        Card lido = lidos.get(1).encontrarCard(1);
        assertEquals("Ação", lidos.get(1).getNome());
        assertEquals(Card.Status.EM_ANDAMENTO, lido.getStatus());
        assertTrue(lido.isBloqueado());
        assertEquals(card.getCriadoEm(), lido.getCriadoEm());
        assertEquals(card.getHistorico(), lido.getHistorico());
        assertEquals(2, lidos.get(1).criarCard("Proximo", "").getId());
    }

    @Test void limitesDoFiltroNaoRecusamArquivoGrandeLegitimo() throws IOException {
        Board board = new Board(1, "Grande");
        for (int i = 0; i < 20_000; i++) board.criarCard("card " + i, "");
        armazenamento.salvar(List.of(board));
        assertEquals(20_000, armazenamento.carregar().get(0).getCards().size());
    }

    @Test void recusaClasseEstranhaSemExecutarCodigo() throws IOException {
        gravar(new ArrayList<>(List.of(new Malicioso())));
        assertRecusadoEMantido();
        assertFalse(Malicioso.executou);
    }

    @Test void recusaClasseComumDoJdkForaDaLista() throws IOException {
        gravar(new HashMap<>(Map.of("a", "b")));
        assertRecusadoEMantido();
    }

    @Test void recusaListaComTamanhoFalso() throws IOException {
        byte[] bytes = gravar(new ArrayList<>());
        // Campo "size" do ArrayList: 4 bytes antes de TC_BLOCKDATA(0x77) 04 <capacidade> TC_ENDBLOCKDATA
        int size = bytes.length - 11;
        assertEquals(0x77, bytes[size + 4]);
        bytes[size] = 0x7F; bytes[size + 1] = (byte) 0xFF; bytes[size + 2] = (byte) 0xFF; bytes[size + 3] = (byte) 0xF0;
        Files.write(arquivo, bytes);
        assertRecusadoEMantido();
    }

    @Test void recusaConteudoInvalido() throws IOException {
        gravar(new ArrayList<>(List.of("nao sou um board")));
        assertRecusadoEMantido();
        gravar(new ArrayList<>(List.of(new Board(1, null))));
        assertRecusadoEMantido();
        Board semDescricao = new Board(1, "b");
        semDescricao.criarCard("t", null);
        gravar(new ArrayList<>(List.of(semDescricao)));
        assertRecusadoEMantido();
        gravar("texto solto");
        assertRecusadoEMantido();
    }

    @Test void recusaArquivoTruncadoOuLixo() throws IOException {
        byte[] bytes = gravar(new ArrayList<>(List.of(new Board(1, "b"))));
        Files.write(arquivo, Arrays.copyOf(bytes, bytes.length / 2));
        assertRecusadoEMantido();
        Files.write(arquivo, "lixo".getBytes(StandardCharsets.UTF_8));
        assertRecusadoEMantido();
        Files.write(arquivo, new byte[0]);
        assertRecusadoEMantido();
    }

    @Test void falhaAoSalvarPreservaArquivoAnterior() throws IOException {
        armazenamento.salvar(List.of(new Board(1, "original")));
        Board naoSerializavel = new Board(2, "x") {
            final Object falha = new Object();
        };
        assertThrows(IOException.class, () -> armazenamento.salvar(List.of(naoSerializavel)));
        assertEquals("original", armazenamento.carregar().get(0).getNome());
        try (Stream<Path> arquivos = Files.list(pasta)) { assertEquals(1, arquivos.count()); }
    }
}
