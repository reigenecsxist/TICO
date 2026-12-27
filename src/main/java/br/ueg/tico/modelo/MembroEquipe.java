package br.ueg.tico.modelo;

import jakarta.persistence.Embeddable;

/**
 * Pessoa que já faz parte da equipe de um projeto.
 */
@Embeddable
public class MembroEquipe {

    private String nome;
    private String papel;         // "Orientador", "Líder Discente", "Pesquisador"
    private String classePapel;   // classe CSS extra do selo (cor)
    private String descricao;     // "Sistemas para Internet • 4º Período"
    private String avatarUrl;

    protected MembroEquipe() {
    }

    public MembroEquipe(String nome, String papel, String classePapel, String descricao, String avatarUrl) {
        this.nome = nome;
        this.papel = papel;
        this.classePapel = classePapel;
        this.descricao = descricao;
        this.avatarUrl = avatarUrl;
    }

    public String getNome() { return nome; }
    public String getPapel() { return papel; }
    public String getClassePapel() { return classePapel; }
    public String getDescricao() { return descricao; }
    public String getAvatarUrl() { return avatarUrl; }
}
