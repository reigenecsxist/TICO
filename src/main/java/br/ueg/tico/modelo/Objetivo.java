package br.ueg.tico.modelo;

/**
 * O que a pessoa procura no TICO. Escolhido no cadastro, como no LinkedIn
 * ("procurando oportunidade" ou "recrutando"), e pode ser trocado depois
 * em Configurações.
 */
public enum Objetivo {

    PARTICIPAR("Quero participar de projetos", "Aparece no Banco de Talentos e pode se candidatar às vagas."),
    RECRUTAR("Quero montar a equipe do meu projeto", "Publica projetos com vagas e escolhe quem entra na equipe.");

    private final String titulo;
    private final String descricao;

    Objetivo(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
}
