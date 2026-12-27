package br.ueg.tico.modelo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Estudante, pesquisador ou docente cadastrado no TICO.
 * O usuário logado e os talentos do Banco de Talentos são objetos desta
 * mesma classe: um talento é só outro usuário visto por quem está logado.
 *
 * @Entity: o JPA cria a tabela "usuario" a partir desta classe, com uma
 * coluna para cada atributo. As listas (@ElementCollection) viram tabelas
 * auxiliares, como usuario_habilidade.
 */
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // o banco gera o número: 1, 2, 3...
    private Long id;
    private String nome;
    @Column(unique = true)
    private String email;
    private String senhaHash;        // nunca a senha: só o hash BCrypt dela
    @Enumerated(EnumType.STRING)
    private Objetivo objetivo = Objetivo.PARTICIPAR;
    private String matricula;
    private String curso;
    private String periodo;
    private String campus;
    private String campusSlug;       // usado nos filtros: "pires-do-rio", "anapolis"...
    private String titulo;           // frase de apresentação: "Desenvolvedor Fullstack | ..."
    private String especialidade;
    @Column(length = 2000)
    private String bio;
    private String avatarUrl;
    private String githubUrl;
    private String linkedinUrl;
    private String lattesUrl;
    private String dataIngresso;
    private String instituicao = "Universidade Estadual de Goiás - UEG";

    @ElementCollection
    @CollectionTable(name = "usuario_habilidade")
    @OrderColumn(name = "ordem")
    private List<Habilidade> habilidades = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "usuario_idioma")
    @Column(name = "idioma")
    @OrderColumn(name = "ordem")
    private List<String> idiomas = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "usuario_participacao")
    @OrderColumn(name = "ordem")
    private List<Participacao> participacoes = new ArrayList<>();

    @Embedded
    private ConfiguracoesConta configuracoes = new ConfiguracoesConta();

    // Disponibilidade para projetos (Banco de Talentos)
    private String disponibilidade;          // palavras para o filtro: "imediata bolsa"
    private String disponibilidadeTexto;     // texto do selo: "Início Imediato"
    private String disponibilidadeClasse;    // classe CSS do selo: "avail-open"
    private LocalDate dataCadastro;
    private int afinidade;                   // % de afinidade com o usuário logado

    protected Usuario() {
        // construtor vazio exigido pelo JPA
    }

    public Usuario(String nome, String curso, String periodo, String campus, String campusSlug) {
        this.nome = nome;
        this.curso = curso;
        this.periodo = periodo;
        this.campus = campus;
        this.campusSlug = campusSlug;
    }

    /** "Agronomia (5º período)" */
    public String getCursoComPeriodo() {
        return periodo == null ? curso : curso + " (" + periodo + ")";
    }

    /** "98% Match" (quem acabou de se cadastrar ainda não tem afinidade calculada) */
    public String getMatch() {
        return afinidade > 0 ? afinidade + "% Match" : "Novo talento";
    }

    /** Quem está no modo "montar equipe" pode publicar projetos. */
    public boolean isRecrutador() {
        return objetivo == Objetivo.RECRUTAR;
    }

    /** Lista simples dos nomes das habilidades, para comparar com as vagas. */
    public List<String> getNomesHabilidades() {
        List<String> nomes = new ArrayList<>();
        for (Habilidade h : habilidades) {
            nomes.add(h.getNome());
        }
        return nomes;
    }

    public String getPrimeiroNome() {
        return nome.split(" ")[0];
    }

    /** As telas antigas chamam o título de "cargo". */
    public String getCargo() {
        return titulo;
    }

    /** Nomes das habilidades separados por "|", para o JavaScript comparar com as vagas. */
    public String getHabilidadesTexto() {
        return String.join("|", getNomesHabilidades());
    }

    public void adicionarHabilidade(String nome, String icone) {
        habilidades.add(new Habilidade(nome, icone));
    }

    // ---------------- getters e setters ----------------

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public Objetivo getObjetivo() { return objetivo; }
    public void setObjetivo(Objetivo objetivo) { this.objetivo = objetivo; }
    public ConfiguracoesConta getConfiguracoes() { return configuracoes; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getCampusSlug() { return campusSlug; }
    public void setCampusSlug(String campusSlug) { this.campusSlug = campusSlug; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getLattesUrl() { return lattesUrl; }
    public void setLattesUrl(String lattesUrl) { this.lattesUrl = lattesUrl; }
    public String getDataIngresso() { return dataIngresso; }
    public void setDataIngresso(String dataIngresso) { this.dataIngresso = dataIngresso; }
    public String getInstituicao() { return instituicao; }
    public List<Habilidade> getHabilidades() { return habilidades; }
    public List<String> getIdiomas() { return idiomas; }
    public List<Participacao> getParticipacoes() { return participacoes; }
    public String getDisponibilidade() { return disponibilidade; }
    public String getDisponibilidadeTexto() { return disponibilidadeTexto; }
    public String getDisponibilidadeClasse() { return disponibilidadeClasse; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate dataCadastro) { this.dataCadastro = dataCadastro; }
    public int getAfinidade() { return afinidade; }
    public void setAfinidade(int afinidade) { this.afinidade = afinidade; }

    public void setDisponibilidade(String palavras, String texto, String classeCss) {
        this.disponibilidade = palavras;
        this.disponibilidadeTexto = texto;
        this.disponibilidadeClasse = classeCss;
    }
}
