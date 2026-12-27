package br.ueg.tico.modelo;

/**
 * Linha "rótulo: valor" dos cards de edital (ex: "Valor da Bolsa: R$ 700,00").
 */
public class ItemMeta {

    private String rotulo;
    private String valor;
    private boolean destaque;   // mostra o valor na cor de destaque

    public ItemMeta(String rotulo, String valor, boolean destaque) {
        this.rotulo = rotulo;
        this.valor = valor;
        this.destaque = destaque;
    }

    public String getRotulo() { return rotulo; }
    public String getValor() { return valor; }
    public boolean isDestaque() { return destaque; }
}
