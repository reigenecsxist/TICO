package br.ueg.tico.modelo;

/**
 * Item do quadro "Avisos da Comunidade GAIO" no perfil.
 */
public class AvisoComunidade {

    private String titulo;
    private String conteudo;

    public AvisoComunidade(String titulo, String conteudo) {
        this.titulo = titulo;
        this.conteudo = conteudo;
    }

    public String getTitulo() { return titulo; }
    public String getConteudo() { return conteudo; }
}
