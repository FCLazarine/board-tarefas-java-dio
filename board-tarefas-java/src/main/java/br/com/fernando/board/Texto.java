package br.com.fernando.board;

final class Texto {
    private Texto() { }

    /**
     * Troca por espaco os caracteres de controle (ESC, quebras de linha etc.) e os que invertem a
     * direcao do texto, para que um titulo ou motivo nao manipule o terminal nem forje linhas do historico.
     */
    static String limpar(String texto) {
        return texto.replaceAll("[\\p{Cc}\\u2028\\u2029\\u202A-\\u202E\\u2066-\\u2069]", " ");
    }
}
