package br.ueg.tico.modelo;

/**
 * Números do topo do Banco de Talentos.
 */
public class EstatisticasTalentos {

    private int totalTalentos;
    private int totalCampus;
    private int disponiveisImediato;
    private int bolsistasAtivos;

    public EstatisticasTalentos(int totalTalentos, int totalCampus, int disponiveisImediato, int bolsistasAtivos) {
        this.totalTalentos = totalTalentos;
        this.totalCampus = totalCampus;
        this.disponiveisImediato = disponiveisImediato;
        this.bolsistasAtivos = bolsistasAtivos;
    }

    public int getTotalTalentos() { return totalTalentos; }
    public int getTotalCampus() { return totalCampus; }
    public int getDisponiveisImediato() { return disponiveisImediato; }
    public int getBolsistasAtivos() { return bolsistasAtivos; }
}
