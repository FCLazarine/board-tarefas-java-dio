package br.com.fernando.board;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CardTest {
    private final Board board = new Board(1, "Estudos");
    private final Card card = board.criarCard("Maven", "aprender");

    @Test void avancaAteConcluidoEPara() {
        assertEquals(Card.Status.INICIAL, card.getStatus());
        card.avancar();
        assertEquals(Card.Status.EM_ANDAMENTO, card.getStatus());
        card.avancar();
        assertEquals(Card.Status.CONCLUIDO, card.getStatus());
        assertThrows(IllegalStateException.class, card::avancar);
        assertThrows(IllegalStateException.class, card::cancelar);
        assertThrows(IllegalStateException.class, () -> card.bloquear("motivo"));
        assertEquals(3, card.getHistorico().size());
    }

    @Test void cardBloqueadoNaoMudaDeColuna() {
        card.bloquear("espera");
        assertThrows(IllegalStateException.class, card::avancar);
        assertThrows(IllegalStateException.class, card::cancelar);
        assertThrows(IllegalStateException.class, () -> card.bloquear("de novo"));
        assertEquals(Card.Status.INICIAL, card.getStatus());
        card.desbloquear("ok");
        card.avancar();
        assertEquals(Card.Status.EM_ANDAMENTO, card.getStatus());
    }

    @Test void cardCanceladoEFinal() {
        card.cancelar();
        assertThrows(IllegalStateException.class, card::avancar);
        assertThrows(IllegalStateException.class, card::cancelar);
    }

    @Test void exigeMotivoETitulo() {
        assertThrows(IllegalArgumentException.class, () -> card.bloquear(" "));
        assertFalse(card.isBloqueado());
        assertThrows(IllegalArgumentException.class, () -> board.criarCard(" ", ""));
    }

    @Test void encontraCardPorIdENaoExpoeListasInternas() {
        Card outro = board.criarCard("Git", "");
        assertSame(outro, board.encontrarCard(2));
        assertThrows(IllegalArgumentException.class, () -> board.encontrarCard(99));
        assertThrows(UnsupportedOperationException.class, () -> board.getCards().clear());
        assertThrows(UnsupportedOperationException.class, () -> card.getHistorico().clear());
    }
}
