package br.ueg.tico.modelo;

/**
 * Números do card de resumo do perfil no Feed.
 */
public class Metricas {

    private int viewsPerfil;
    private int totalMatches;
    private int projetosAtivos;

    public Metricas(int viewsPerfil, int totalMatches, int projetosAtivos) {
        this.viewsPerfil = viewsPerfil;
        this.totalMatches = totalMatches;
        this.projetosAtivos = projetosAtivos;
    }

    public int getViewsPerfil() { return viewsPerfil; }
    public int getTotalMatches() { return totalMatches; }
    public int getProjetosAtivos() { return projetosAtivos; }
}
