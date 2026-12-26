package br.com.fernando.board;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final String nome;
    private final List<Card> cards = new ArrayList<>();
    private int proximoCardId = 1;

    public Board(int id, String nome) { this.id = id; this.nome = nome; }
    public Card criarCard(String titulo, String descricao) {
        if (titulo.isBlank()) throw new IllegalArgumentException("Titulo obrigatorio.");
        Card card = new Card(proximoCardId++, titulo, descricao);
        cards.add(card);
        return card;
    }
    public Card encontrarCard(int id) {
        return cards.stream().filter(card -> card.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Card nao encontrado."));
    }
    /** Confere os dados lidos de arquivo, que nao passam pelo construtor. */
    boolean integro() {
        if (nome == null || cards == null) return false;
        for (Object card : cards)
            if (!(card instanceof Card c) || !c.integro()) return false;
        return true;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public List<Card> getCards() { return List.copyOf(cards); }
}
