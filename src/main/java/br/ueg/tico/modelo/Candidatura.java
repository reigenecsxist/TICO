package br.ueg.tico.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pedido de um estudante para entrar numa vaga de um projeto.
 * Tabela "candidatura": cada linha liga um estudante a uma vaga.
 */
@Entity
public class Candidatura {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Usuario estudante;

    @ManyToOne(optional = false)
    private Projeto projeto;

    @ManyToOne(optional = false)
    private Vaga vaga;

    @Column(length = 2000)
    private String mensagem;

    private int afinidade;    // % das competências da vaga que o estudante tem

    @Enumerated(EnumType.STRING)
    private SituacaoCandidatura situacao = SituacaoCandidatura.ENVIADA;

    private LocalDateTime enviadaEm;
    private LocalDateTime respondidaEm;

    protected Candidatura() {
    }

    public Candidatura(Usuario estudante, Vaga vaga, String mensagem, int afinidade) {
        this.estudante = estudante;
        this.vaga = vaga;
        this.projeto = vaga.getProjeto();
        this.mensagem = mensagem;
        this.afinidade = afinidade;
        this.enviadaEm = LocalDateTime.now();
    }

    public boolean isPendente() {
        return situacao == SituacaoCandidatura.ENVIADA;
    }

    public void responder(boolean aceita) {
        this.situacao = aceita ? SituacaoCandidatura.ACEITA : SituacaoCandidatura.RECUSADA;
        this.respondidaEm = LocalDateTime.now();
    }

    public String getEnviadaEmFormatada() {
        return enviadaEm.format(FORMATO);
    }

    public Long getId() { return id; }
    public Usuario getEstudante() { return estudante; }
    public Projeto getProjeto() { return projeto; }
    public Vaga getVaga() { return vaga; }
    public String getMensagem() { return mensagem; }
    public int getAfinidade() { return afinidade; }
    public SituacaoCandidatura getSituacao() { return situacao; }
    public LocalDateTime getEnviadaEm() { return enviadaEm; }
    public LocalDateTime getRespondidaEm() { return respondidaEm; }
}
