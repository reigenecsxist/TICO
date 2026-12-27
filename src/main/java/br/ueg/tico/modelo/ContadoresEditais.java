package br.ueg.tico.modelo;

/**
 * Quantidade de editais/eventos de cada tipo, mostrada nos botões de filtro.
 */
public class ContadoresEditais {

    private int todos;
    private int bolsas;
    private int extensao;
    private int hackathons;
    private int eventos;

    public ContadoresEditais(int todos, int bolsas, int extensao, int hackathons, int eventos) {
        this.todos = todos;
        this.bolsas = bolsas;
        this.extensao = extensao;
        this.hackathons = hackathons;
        this.eventos = eventos;
    }

    public int getTodos() { return todos; }
    public int getBolsas() { return bolsas; }
    public int getExtensao() { return extensao; }
    public int getHackathons() { return hackathons; }
    public int getEventos() { return eventos; }
}
