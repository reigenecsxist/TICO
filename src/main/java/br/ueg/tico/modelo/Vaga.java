package br.ueg.tico.modelo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma função aberta dentro de um projeto (ex: Desenvolvedor Backend).
 * A quantidade diminui quando o coordenador aceita um candidato.
 */
@Entity
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Projeto projeto;
    private String titulo;
    private String cargaHoraria;   // "12h semanais • Bolsa de Extensão UEG (R$ 700,00/mês)"
    private int quantidade;
    @Column(length = 2000)
    private String descricao;

    @ElementCollection
    @CollectionTable(name = "vaga_habilidade")
    @OrderColumn(name = "ordem")
    private List<Habilidade> habilidades = new ArrayList<>();

    protected Vaga() {
        // construtor vazio exigido pelo JPA
    }

    public Vaga(String titulo, String cargaHoraria, int quantidade, String descricao) {
        this.titulo = titulo;
        this.cargaHoraria = cargaHoraria;
        this.quantidade = quantidade;
        this.descricao = descricao;
    }

    public Vaga habilidade(String nome, String icone) {
        habilidades.add(new Habilidade(nome, icone));
        return this;
    }

    /** Nomes das habilidades exigidas separados por "|", lidos pelo JavaScript da candidatura. */
    public String getHabilidadesTexto() {
        return String.join("|", getNomesHabilidades());
    }

    public List<String> getNomesHabilidades() {
        List<String> nomes = new ArrayList<>();
        for (Habilidade h : habilidades) {
            nomes.add(h.getNome());
        }
        return nomes;
    }

    public String getTextoQuantidade() {
        if (quantidade == 0) return "Preenchida";
        return quantidade + (quantidade == 1 ? " Vaga" : " Vagas");
    }

    /** Um candidato foi aceito: sobra uma vaga a menos. */
    public void ocuparUmaVaga() {
        if (quantidade > 0) quantidade--;
    }

    /** Atualiza os dados vindos do formulário de edição do projeto. */
    public void atualizar(String titulo, String cargaHoraria, int quantidade, String descricao, List<Habilidade> novas) {
        this.titulo = titulo;
        this.cargaHoraria = cargaHoraria;
        this.quantidade = quantidade;
        this.descricao = descricao;
        this.habilidades.clear();
        this.habilidades.addAll(novas);
    }

    public Long getId() { return id; }
    public Projeto getProjeto() { return projeto; }
    void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public String getTitulo() { return titulo; }
    public String getCargaHoraria() { return cargaHoraria; }
    public int getQuantidade() { return quantidade; }
    public String getDescricao() { return descricao; }
    public List<Habilidade> getHabilidades() { return habilidades; }
}
