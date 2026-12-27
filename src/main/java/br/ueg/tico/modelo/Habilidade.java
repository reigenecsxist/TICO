package br.ueg.tico.modelo;

import jakarta.persistence.Embeddable;

/**
 * Uma competência técnica (Java, Hidroponia, Figma...) com o ícone do
 * Font Awesome que aparece na etiqueta (ex: "fa-brands fa-java").
 *
 * @Embeddable: não tem tabela própria. Fica guardada junto de quem a possui
 * (usuario_habilidade, projeto_competencia, vaga_habilidade...).
 */
@Embeddable
public class Habilidade {

    private String nome;
    private String icone;

    protected Habilidade() {
        // construtor vazio exigido pelo JPA
    }

    public Habilidade(String nome, String icone) {
        this.nome = nome;
        this.icone = icone;
    }

    public String getNome() {
        return nome;
    }

    public String getIcone() {
        return icone;
    }
}
