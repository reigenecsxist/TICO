package br.ueg.tico.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Publicação do Feed. Os blocos opcionais (oportunidade, imagem e anexo)
 * ficam nulos quando a publicação não tem aquele bloco, e o HTML só
 * mostra o que existe (th:if).
 */
public class Post {

    private Long id;

    // autor
    private String autorNome;
    private String autorDescricao;
    private String autorAvatar;
    private String autorSelo;          // "Orientador", "Estudante Líder" (pode ser nulo)
    private String autorSeloClasse;
    private boolean autorVerificado;   // canal oficial
    private String tempo;              // "Há 2 horas • UEG Pública"

    // etiqueta colorida acima do texto
    private String etiquetaTexto;
    private String etiquetaIcone;
    private String etiquetaClasse;     // "", "badge-conquista", "badge-official"

    private List<String> paragrafos = new ArrayList<>();   // aceitam <strong> e links

    // blocos opcionais
    private Oportunidade oportunidade;
    private String imagemUrl;
    private String imagemDescricao;
    private String anexoNome;
    private String anexoDescricao;

    // números e ações
    private List<String> reacoes = new ArrayList<>();      // "like", "idea", "applaud"
    private int apoios;
    private String textoApoios = "pessoas apoiaram";
    private int comentarios;
    private int compartilhamentos;
    private boolean apoiadoPeloUsuario;
    private String acaoApoio = "Apoiar";
    private String acaoApoioIcone = "fa-regular fa-thumbs-up";
    private Long projetoId;            // quando a publicação fala de um projeto
    private List<Comentario> listaComentarios = new ArrayList<>();
    private String textoCampoComentario = "Escreva um comentário...";

    public Post(Long id, String autorNome, String autorDescricao, String autorAvatar, String tempo) {
        this.id = id;
        this.autorNome = autorNome;
        this.autorDescricao = autorDescricao;
        this.autorAvatar = autorAvatar;
        this.tempo = tempo;
    }

    public void setAutorSelo(String selo, String classe) {
        this.autorSelo = selo;
        this.autorSeloClasse = classe;
    }

    public void setEtiqueta(String texto, String icone, String classe) {
        this.etiquetaTexto = texto;
        this.etiquetaIcone = icone;
        this.etiquetaClasse = classe;
    }

    public void setImagem(String url, String descricao) {
        this.imagemUrl = url;
        this.imagemDescricao = descricao;
    }

    public void setAnexo(String nome, String descricao) {
        this.anexoNome = nome;
        this.anexoDescricao = descricao;
    }

    public void setApoios(int apoios, String texto) {
        this.apoios = apoios;
        this.textoApoios = texto;
    }

    public void setAcaoApoio(String texto, String icone) {
        this.acaoApoio = texto;
        this.acaoApoioIcone = icone;
    }

    // ---------------- getters e setters ----------------

    public Long getId() { return id; }
    public String getAutorNome() { return autorNome; }
    public String getAutorDescricao() { return autorDescricao; }
    public String getAutorAvatar() { return autorAvatar; }
    public String getAutorSelo() { return autorSelo; }
    public String getAutorSeloClasse() { return autorSeloClasse; }
    public boolean isAutorVerificado() { return autorVerificado; }
    public void setAutorVerificado(boolean autorVerificado) { this.autorVerificado = autorVerificado; }
    public String getTempo() { return tempo; }
    public String getEtiquetaTexto() { return etiquetaTexto; }
    public String getEtiquetaIcone() { return etiquetaIcone; }
    public String getEtiquetaClasse() { return etiquetaClasse; }
    public List<String> getParagrafos() { return paragrafos; }
    public Oportunidade getOportunidade() { return oportunidade; }
    public void setOportunidade(Oportunidade oportunidade) { this.oportunidade = oportunidade; }
    public String getImagemUrl() { return imagemUrl; }
    public String getImagemDescricao() { return imagemDescricao; }
    public String getAnexoNome() { return anexoNome; }
    public String getAnexoDescricao() { return anexoDescricao; }
    public List<String> getReacoes() { return reacoes; }
    public int getApoios() { return apoios; }
    public String getTextoApoios() { return textoApoios; }
    public int getComentarios() { return comentarios; }
    public void setComentarios(int comentarios) { this.comentarios = comentarios; }
    public int getCompartilhamentos() { return compartilhamentos; }
    public void setCompartilhamentos(int compartilhamentos) { this.compartilhamentos = compartilhamentos; }
    public boolean isApoiadoPeloUsuario() { return apoiadoPeloUsuario; }
    public void setApoiadoPeloUsuario(boolean apoiado) { this.apoiadoPeloUsuario = apoiado; }
    public String getAcaoApoio() { return acaoApoio; }
    public String getAcaoApoioIcone() { return acaoApoioIcone; }
    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
    public List<Comentario> getListaComentarios() { return listaComentarios; }
    public String getTextoCampoComentario() { return textoCampoComentario; }
    public void setTextoCampoComentario(String texto) { this.textoCampoComentario = texto; }
}
