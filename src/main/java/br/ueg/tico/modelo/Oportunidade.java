package br.ueg.tico.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Card de vaga que aparece dentro de uma publicação do Feed.
 */
public class Oportunidade {

    private String titulo;
    private String descricao;
    private String bolsa;
    private String rodape;      // "2 vagas abertas • Início Imediato"
    private Long projetoId;
    private List<Habilidade> habilidades = new ArrayList<>();

    public Oportunidade(String titulo, String descricao, String bolsa, String rodape, Long projetoId) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.bolsa = bolsa;
        this.rodape = rodape;
        this.projetoId = projetoId;
    }

    public Oportunidade habilidade(String nome, String icone) {
        habilidades.add(new Habilidade(nome, icone));
        return this;
    }

    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getBolsa() { return bolsa; }
    public String getRodape() { return rodape; }
    public Long getProjetoId() { return projetoId; }
    public List<Habilidade> getHabilidades() { return habilidades; }
}
