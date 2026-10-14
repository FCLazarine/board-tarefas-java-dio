package br.com.fernando.board;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static final Path ARQUIVO = Path.of("boards.dat");
    private static List<Board> boards = new ArrayList<>();

    public static void main(String[] args) {
        carregar();
        while (true) {
            System.out.println("\n=== BOARD DE TAREFAS - DIO ===");
            System.out.println("1 - Criar board | 2 - Listar boards | 3 - Abrir board | 4 - Excluir board | 0 - Sair");
            try {
                switch (numero("Opcao: ")) {
                    case 1 -> criarBoard();
                    case 2 -> listarBoards();
                    case 3 -> abrirBoard();
                    case 4 -> excluirBoard();
                    case 0 -> { salvar(); System.out.println("Ate logo!"); return; }
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Aviso: " + e.getMessage());
            }
        }
    }

    private static void criarBoard() {
        String nome = texto("Nome do board: ");
        if (nome.isBlank()) throw new IllegalArgumentException("Nome obrigatorio.");
        int id = boards.stream().mapToInt(Board::getId).max().orElse(0) + 1;
        boards.add(new Board(id, nome));
        salvar();
        System.out.println("Board criado! ID " + id);
    }

    private static void listarBoards() {
        if (boards.isEmpty()) System.out.println("Nenhum board cadastrado.");
        else boards.forEach(b -> System.out.printf("%d - %s (%d cards)%n", b.getId(), b.getNome(), b.getCards().size()));
    }

    private static Board localizarBoard() {
        int id = numero("ID do board: ");
        return boards.stream().filter(b -> b.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Board nao encontrado."));
    }

    private static void excluirBoard() {
        Board board = localizarBoard();
        if (texto("Digite EXCLUIR para confirmar: ").equals("EXCLUIR")) {
            boards.remove(board);
            salvar();
            System.out.println("Board excluido.");
        } else System.out.println("Exclusao cancelada.");
    }

    private static void abrirBoard() {
        Board board = localizarBoard();
        while (true) {
            System.out.println("\n=== " + board.getNome() + " ===");
            System.out.println("1 - Criar card | 2 - Visualizar board | 3 - Avancar card | 4 - Cancelar card");
            System.out.println("5 - Bloquear card | 6 - Desbloquear card | 7 - Detalhes e historico | 0 - Voltar");
            try {
                int opcao = numero("Opcao: ");
                if (opcao == 0) return;
                switch (opcao) {
                    case 1 -> {
                        Card c = board.criarCard(texto("Titulo: "), texto("Descricao: "));
                        System.out.println("Card criado! ID " + c.getId());
                    }
                    case 2 -> mostrarCards(board);
                    case 3 -> selecionarCard(board).avancar();
                    case 4 -> selecionarCard(board).cancelar();
                    case 5 -> selecionarCard(board).bloquear(texto("Motivo do bloqueio: "));
                    case 6 -> selecionarCard(board).desbloquear(texto("Motivo do desbloqueio: "));
                    case 7 -> detalhes(selecionarCard(board));
                    default -> { System.out.println("Opcao invalida."); continue; }
                }
                if (opcao != 2 && opcao != 7) salvar();
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Aviso: " + e.getMessage());
            }
        }
    }

    private static Card selecionarCard(Board board) { return board.encontrarCard(numero("ID do card: ")); }

    private static void mostrarCards(Board board) {
        for (Card.Status status : Card.Status.values()) {
            System.out.println("\n--- " + status + " ---");
            boolean achou = false;
            for (Card c : board.getCards()) {
                if (c.getStatus() == status) {
                    System.out.printf("#%d %s%s%n", c.getId(), c.getTitulo(), c.isBloqueado() ? " [BLOQUEADO]" : "");
                    achou = true;
                }
            }
            if (!achou) System.out.println("(vazio)");
        }
    }

    private static void detalhes(Card c) {
        System.out.printf("\n#%d %s%nDescricao: %s%nStatus: %s%nBloqueado: %s%nCriado em: %s%nHistorico:%n",
                c.getId(), c.getTitulo(), c.getDescricao(), c.getStatus(), c.isBloqueado(), c.getCriadoEm());
        c.getHistorico().forEach(System.out::println);
    }

    private static String texto(String mensagem) { System.out.print(mensagem); return entrada.nextLine().trim(); }
    private static int numero(String mensagem) {
        try { return Integer.parseInt(texto(mensagem)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Digite um numero inteiro."); }
    }

    @SuppressWarnings("unchecked")
    private static void carregar() {
        if (!Files.exists(ARQUIVO)) return;
        try (ObjectInputStream stream = new ObjectInputStream(Files.newInputStream(ARQUIVO))) {
            boards = (List<Board>) stream.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Nao foi possivel carregar boards.dat: " + e.getMessage());
            System.out.println("O arquivo original sera mantido; evite salvar ate verificar o problema.");
            System.exit(1);
        }
    }

    private static void salvar() {
        try (ObjectOutputStream stream = new ObjectOutputStream(Files.newOutputStream(ARQUIVO))) {
            stream.writeObject(boards);
        } catch (IOException e) { System.out.println("Erro ao salvar dados: " + e.getMessage()); }
    }
}
