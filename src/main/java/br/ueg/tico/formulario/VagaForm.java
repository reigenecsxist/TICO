package br.ueg.tico.formulario;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Uma linha de vaga dentro do formulário de projeto.
 * O id vem preenchido quando a vaga já existe (edição) e vazio quando é nova.
 */
public class VagaForm {

    private Long id;

    @NotBlank(message = "Dê um nome para a vaga.")
    @Size(max = 120, message = "Nome da vaga muito longo.")
    private String titulo;

    @Size(max = 150, message = "Texto muito longo.")
    private String cargaHoraria;

    @Min(value = 0, message = "A quantidade não pode ser negativa.")
    @Max(value = 20, message = "No máximo 20 pessoas por vaga.")
    private int quantidade = 1;

    @Size(max = 1000, message = "A descrição da vaga deve ter no máximo 1000 caracteres.")
    private String descricao;

    @Size(max = 300, message = "Use no máximo 300 caracteres.")
    private String habilidades;   // "Java, Spring Boot"

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(String cargaHoraria) { this.cargaHoraria = cargaHoraria; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getHabilidades() { return habilidades; }
    public void setHabilidades(String habilidades) { this.habilidades = habilidades; }
}
