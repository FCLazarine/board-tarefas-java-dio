package br.com.fernando.board;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Card implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Status { INICIAL, EM_ANDAMENTO, CONCLUIDO, CANCELADO }

    private final int id;
    private final String titulo;
    private final String descricao;
    private final LocalDateTime criadoEm = LocalDateTime.now();
    private final List<String> historico = new ArrayList<>();
    private Status status = Status.INICIAL;
    private boolean bloqueado;

    public Card(int id, String titulo, String descricao) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        registrar("Card criado");
    }

    private void registrar(String evento) { historico.add(LocalDateTime.now() + " - " + evento); }

    public void avancar() {
        verificarDesbloqueado();
        if (status == Status.INICIAL) status = Status.EM_ANDAMENTO;
        else if (status == Status.EM_ANDAMENTO) status = Status.CONCLUIDO;
        else throw new IllegalStateException("Este card nao pode avancar.");
        registrar("Movido para " + status);
    }

    public void cancelar() {
        verificarDesbloqueado();
        if (status == Status.CONCLUIDO || status == Status.CANCELADO)
            throw new IllegalStateException("Card concluido ou cancelado nao pode ser cancelado novamente.");
        status = Status.CANCELADO;
        registrar("Card cancelado");
    }

    public void bloquear(String motivo) {
        if (bloqueado) throw new IllegalStateException("Card ja esta bloqueado.");
        if (status == Status.CONCLUIDO || status == Status.CANCELADO)
            throw new IllegalStateException("Nao e possivel bloquear card finalizado.");
        if (motivo.isBlank()) throw new IllegalArgumentException("Informe o motivo.");
        bloqueado = true;
        registrar("Bloqueado: " + motivo);
    }

    public void desbloquear(String motivo) {
        if (!bloqueado) throw new IllegalStateException("Card nao esta bloqueado.");
        if (motivo.isBlank()) throw new IllegalArgumentException("Informe o motivo.");
        bloqueado = false;
        registrar("Desbloqueado: " + motivo);
    }

    private void verificarDesbloqueado() {
        if (bloqueado) throw new IllegalStateException("Desbloqueie o card primeiro.");
    }

    /** Confere os dados lidos de arquivo, que nao passam pelo construtor. */
    boolean integro() {
        if (titulo == null || descricao == null || criadoEm == null || status == null || historico == null) return false;
        for (Object evento : historico)
            if (!(evento instanceof String)) return false;
        return true;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Status getStatus() { return status; }
    public boolean isBloqueado() { return bloqueado; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public List<String> getHistorico() { return List.copyOf(historico); }
}
