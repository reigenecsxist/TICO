package br.ueg.tico.modelo;

/**
 * Etapas de uma candidatura. Só quem coordena o projeto muda de ENVIADA
 * para ACEITA ou RECUSADA.
 */
public enum SituacaoCandidatura {

    ENVIADA("Aguardando resposta", "bg-yellow", "fa-solid fa-hourglass-half"),
    ACEITA("Aceita", "bg-green", "fa-solid fa-circle-check"),
    RECUSADA("Não aprovada", "bg-gray", "fa-solid fa-circle-xmark");

    private final String texto;
    private final String classeCss;
    private final String icone;

    SituacaoCandidatura(String texto, String classeCss, String icone) {
        this.texto = texto;
        this.classeCss = classeCss;
        this.icone = icone;
    }

    public String getTexto() { return texto; }
    public String getClasseCss() { return classeCss; }
    public String getIcone() { return icone; }
}
