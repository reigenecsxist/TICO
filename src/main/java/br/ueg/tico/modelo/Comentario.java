package br.ueg.tico.modelo;

/**
 * Comentário de uma publicação do Feed.
 */
public class Comentario {

    private String autor;      // "Mariana Alencar • Eng. Agrícola"
    private String avatarUrl;
    private String texto;

    public Comentario(String autor, String avatarUrl, String texto) {
        this.autor = autor;
        this.avatarUrl = avatarUrl;
        this.texto = texto;
    }

    public String getAutor() { return autor; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getTexto() { return texto; }
}
