package br.ueg.tico.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Aviso do sino do cabeçalho (candidatura recebida, resposta, prazo de edital).
 * Cada notificação pertence a um usuário (destinatario).
 */
@Entity
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Usuario destinatario;
    private String tipo;       // convite, vaga, prazo
    private String icone;
    @Column(length = 600)
    private String texto;
    private String link;       // para onde o clique leva
    private boolean lida;
    private LocalDateTime criadaEm = LocalDateTime.now();

    protected Notificacao() {
    }

    public Notificacao(Usuario destinatario, String tipo, String icone, String texto, String link) {
        this.destinatario = destinatario;
        this.tipo = tipo;
        this.icone = icone;
        this.texto = texto;
        this.link = link;
    }

    /** "Agora mesmo", "Há 3 horas", "Ontem", "Há 4 dias" */
    public String getTempo() {
        long minutos = Duration.between(criadaEm, LocalDateTime.now()).toMinutes();
        if (minutos < 1) return "Agora mesmo";
        if (minutos < 60) return "Há " + minutos + (minutos == 1 ? " minuto" : " minutos");
        long horas = minutos / 60;
        if (horas < 24) return "Há " + horas + (horas == 1 ? " hora" : " horas");
        long dias = horas / 24;
        if (dias == 1) return "Ontem";
        return "Há " + dias + " dias";
    }

    public Long getId() { return id; }
    public Usuario getDestinatario() { return destinatario; }
    public void setDestinatario(Usuario destinatario) { this.destinatario = destinatario; }
    public String getTipo() { return tipo; }
    public String getIcone() { return icone; }
    public String getTexto() { return texto; }
    public String getLink() { return link; }
    public boolean isLida() { return lida; }
    public void setLida(boolean lida) { this.lida = lida; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
}
