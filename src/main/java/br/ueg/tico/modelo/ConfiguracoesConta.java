package br.ueg.tico.modelo;

import jakarta.persistence.Embeddable;

/**
 * Preferências da tela de Configurações (interruptores liga/desliga).
 * Os nomes dos atributos são iguais aos "name" dos checkboxes do HTML.
 * Fica guardada na própria tabela do usuário (@Embeddable).
 */
@Embeddable
public class ConfiguracoesConta {

    private boolean visivelBancoTalentos = true;
    private boolean receberConvites = true;
    private boolean interesseBolsas = true;
    private boolean disponivelVoluntario = false;
    private boolean notificarEditais = true;
    private boolean notificarMatch = true;
    private boolean boletimSemanal = false;

    public boolean isVisivelBancoTalentos() { return visivelBancoTalentos; }
    public void setVisivelBancoTalentos(boolean v) { this.visivelBancoTalentos = v; }
    public boolean isReceberConvites() { return receberConvites; }
    public void setReceberConvites(boolean v) { this.receberConvites = v; }
    public boolean isInteresseBolsas() { return interesseBolsas; }
    public void setInteresseBolsas(boolean v) { this.interesseBolsas = v; }
    public boolean isDisponivelVoluntario() { return disponivelVoluntario; }
    public void setDisponivelVoluntario(boolean v) { this.disponivelVoluntario = v; }
    public boolean isNotificarEditais() { return notificarEditais; }
    public void setNotificarEditais(boolean v) { this.notificarEditais = v; }
    public boolean isNotificarMatch() { return notificarMatch; }
    public void setNotificarMatch(boolean v) { this.notificarMatch = v; }
    public boolean isBoletimSemanal() { return boletimSemanal; }
    public void setBoletimSemanal(boolean v) { this.boletimSemanal = v; }
}
