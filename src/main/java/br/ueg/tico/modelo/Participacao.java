package br.ueg.tico.modelo;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;

/**
 * Ligação entre um usuário e um projeto: papel na equipe e situação.
 * Aparece na linha do tempo do perfil e no currículo.
 * Quando uma candidatura é aceita, uma participação nova é criada.
 */
@Embeddable
public class Participacao {

    @ManyToOne
    private Projeto projeto;
    private String papel;      // "Bolsista PIBIC", "Líder discente"...
    private String situacao;   // "Concluído", "Em andamento"
    private boolean concluida;
    private String detalhe;    // texto pequeno: "Equipe de 3 pessoas • Bolsista PIBIC"

    protected Participacao() {
    }

    public Participacao(Projeto projeto, String papel, String situacao, boolean concluida, String detalhe) {
        this.projeto = projeto;
        this.papel = papel;
        this.situacao = situacao;
        this.concluida = concluida;
        this.detalhe = detalhe;
    }

    public Projeto getProjeto() { return projeto; }
    public String getPapel() { return papel; }
    public String getSituacao() { return situacao; }
    public boolean isConcluida() { return concluida; }
    public String getDetalhe() { return detalhe; }
}
