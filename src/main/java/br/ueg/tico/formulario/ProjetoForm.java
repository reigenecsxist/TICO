package br.ueg.tico.formulario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Dados da tela de publicar e editar projeto.
 * @Valid em "vagas" faz o Spring validar também cada VagaForm da lista.
 */
public class ProjetoForm {

    @NotBlank(message = "Dê um título ao projeto.")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.")
    private String titulo;

    @NotBlank(message = "Escolha a categoria.")
    private String categoria;

    @NotBlank(message = "Escolha o câmpus.")
    private String campus;

    @NotBlank(message = "Escreva um resumo curto.")
    @Size(max = 180, message = "O resumo deve ter no máximo 180 caracteres.")
    private String resumo;

    @NotBlank(message = "Descreva o projeto.")
    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
    private String descricao;

    @Size(max = 5000, message = "O texto deve ter no máximo 5000 caracteres.")
    private String sobre;          // parágrafos separados por linha em branco

    @Size(max = 80, message = "Texto muito longo.")
    private String edital;

    @Size(max = 80, message = "Texto muito longo.")
    private String vigencia;

    @NotBlank(message = "Informe pelo menos uma competência.")
    @Size(max = 400, message = "Use no máximo 400 caracteres.")
    private String competencias;   // "Java, Eletrônica, Hidroponia"

    private boolean vagasAbertas = true;
    private boolean emAnalise;

    @Valid
    private List<VagaForm> vagas = new ArrayList<>();

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getSobre() { return sobre; }
    public void setSobre(String sobre) { this.sobre = sobre; }
    public String getEdital() { return edital; }
    public void setEdital(String edital) { this.edital = edital; }
    public String getVigencia() { return vigencia; }
    public void setVigencia(String vigencia) { this.vigencia = vigencia; }
    public String getCompetencias() { return competencias; }
    public void setCompetencias(String competencias) { this.competencias = competencias; }
    public boolean isVagasAbertas() { return vagasAbertas; }
    public void setVagasAbertas(boolean vagasAbertas) { this.vagasAbertas = vagasAbertas; }
    public boolean isEmAnalise() { return emAnalise; }
    public void setEmAnalise(boolean emAnalise) { this.emAnalise = emAnalise; }
    public List<VagaForm> getVagas() { return vagas; }
    public void setVagas(List<VagaForm> vagas) { this.vagas = vagas; }
}
