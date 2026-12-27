package br.ueg.tico.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;

import java.util.ArrayList;
import java.util.List;

/**
 * Projeto de extensão, pesquisa ou inovação com vagas para estudantes.
 * Tabela "projeto"; as vagas ficam na tabela "vaga" (uma linha por vaga).
 */
@Entity
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    @Column(length = 500)
    private String resumo;             // texto curto do card em Explorar
    @Column(length = 3000)
    private String descricao;          // texto do topo da página do projeto

    @ElementCollection
    @CollectionTable(name = "projeto_paragrafo")
    @Column(name = "texto", length = 5000)
    @OrderColumn(name = "ordem")
    private List<String> paragrafos = new ArrayList<>();   // "Sobre o projeto"

    /** Quem publicou o projeto: só essa pessoa edita e escolhe os candidatos. */
    @ManyToOne
    private Usuario coordenador;
    private String categoria;          // "Extensão", "Pesquisa", "Inovação"
    private String categoriaIcone;
    private String edital;             // "Edital 04/2026"
    private boolean vagasAbertas = true;
    private boolean emAnalise = false;    // vagas fechadas enquanto o líder analisa candidatos
    private String liderNome;          // nome curto do card: "Prof. Ricardo A."
    private String liderNomeCompleto;
    private String liderDescricao;     // "UEG Anápolis (CET)"
    private String liderAvatar;
    private String campus;
    private String vigencia;

    @ElementCollection
    @CollectionTable(name = "projeto_habilidade")
    @OrderColumn(name = "ordem")
    private List<Habilidade> habilidades = new ArrayList<>();    // até 3, para o card

    @ElementCollection
    @CollectionTable(name = "projeto_competencia")
    @OrderColumn(name = "ordem")
    private List<Habilidade> competencias = new ArrayList<>();   // todas, para a página

    // cascade: salvar ou apagar o projeto salva ou apaga as vagas junto.
    // orphanRemoval: tirar uma vaga da lista apaga a vaga do banco.
    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Vaga> vagas = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "projeto_membro")
    @OrderColumn(name = "ordem")
    private List<MembroEquipe> equipe = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "projeto_arquivo")
    @Column(name = "arquivo")
    @OrderColumn(name = "ordem")
    private List<String> arquivos = new ArrayList<>();

    protected Projeto() {
        // construtor vazio exigido pelo JPA
    }

    public Projeto(String titulo, String categoria, String categoriaIcone) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.categoriaIcone = categoriaIcone;
    }

    /** Soma das vagas abertas em todas as funções do projeto. */
    public int getTotalVagas() {
        int total = 0;
        for (Vaga v : vagas) {
            total += v.getQuantidade();
        }
        return total;
    }

    /** "3 Vagas", "2 Vagas (Análise)" ou "Equipe completa" */
    public String getTextoVagas() {
        int total = getTotalVagas();
        if (!vagasAbertas || total == 0) return "Equipe completa";
        String texto = total + (total == 1 ? " Vaga" : " Vagas");
        return emAnalise ? texto + " (Análise)" : texto;
    }

    /** Cor do selo de vagas: verde quando aberto, amarelo em análise, cinza quando fechado. */
    public String getClasseVagas() {
        if (!vagasAbertas || getTotalVagas() == 0) return "bg-gray";
        return emAnalise ? "bg-yellow" : "bg-green";
    }

    /** Só aceita candidaturas com vagas abertas e fora do período de análise. */
    public boolean isAceitaCandidaturas() {
        return vagasAbertas && !emAnalise && getTotalVagas() > 0;
    }

    /** Põe a vaga na lista e avisa a vaga de qual projeto ela é (os dois lados da relação). */
    public void adicionarVaga(Vaga vaga) {
        vaga.setProjeto(this);
        vagas.add(vaga);
    }

    public Vaga buscarVaga(Long idVaga) {
        for (Vaga v : vagas) {
            if (v.getId() != null && v.getId().equals(idVaga)) {
                return v;
            }
        }
        return null;
    }

    /** O projeto pertence a este usuário? */
    public boolean isCoordenadoPor(Usuario usuario) {
        return usuario != null && coordenador != null && coordenador.getId().equals(usuario.getId());
    }

    public void adicionarHabilidade(String nome, String icone) {
        habilidades.add(new Habilidade(nome, icone));
    }

    public void adicionarCompetencia(String nome, String icone) {
        competencias.add(new Habilidade(nome, icone));
    }

    // ---------------- getters e setters ----------------

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setCategoria(String categoria, String icone) { this.categoria = categoria; this.categoriaIcone = icone; }
    public Usuario getCoordenador() { return coordenador; }
    public void setCoordenador(Usuario coordenador) { this.coordenador = coordenador; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public List<String> getParagrafos() { return paragrafos; }
    public String getCategoria() { return categoria; }
    public String getCategoriaIcone() { return categoriaIcone; }
    public String getEdital() { return edital; }
    public void setEdital(String edital) { this.edital = edital; }
    public boolean isVagasAbertas() { return vagasAbertas; }
    public void setVagasAbertas(boolean vagasAbertas) { this.vagasAbertas = vagasAbertas; }
    public boolean isEmAnalise() { return emAnalise; }
    public void setEmAnalise(boolean emAnalise) { this.emAnalise = emAnalise; }
    public String getLiderNome() { return liderNome; }
    public String getLiderNomeCompleto() { return liderNomeCompleto; }
    public String getLiderDescricao() { return liderDescricao; }
    public String getLiderAvatar() { return liderAvatar; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getVigencia() { return vigencia; }
    public void setVigencia(String vigencia) { this.vigencia = vigencia; }
    public List<Habilidade> getHabilidades() { return habilidades; }
    public List<Habilidade> getCompetencias() { return competencias; }
    public List<Vaga> getVagas() { return vagas; }
    public List<MembroEquipe> getEquipe() { return equipe; }
    public List<String> getArquivos() { return arquivos; }

    public void setLider(String nomeCurto, String nomeCompleto, String descricao, String avatarUrl) {
        this.liderNome = nomeCurto;
        this.liderNomeCompleto = nomeCompleto;
        this.liderDescricao = descricao;
        this.liderAvatar = avatarUrl;
    }
}
