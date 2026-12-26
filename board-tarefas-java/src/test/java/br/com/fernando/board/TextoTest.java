package br.com.fernando.board;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextoTest {
    @Test void removeSequenciasDeControle() {
        assertEquals(" [2Jtitulo", Texto.limpar("\u001B[2Jtitulo"));
        assertEquals("a b c d e", Texto.limpar("a\nb\rc\u202Ed\u009Be"));
    }

    @Test void preservaAcentosEEmoji() {
        assertEquals("Ação ☕ 👩‍💻", Texto.limpar("Ação ☕ 👩‍💻"));
    }
}
