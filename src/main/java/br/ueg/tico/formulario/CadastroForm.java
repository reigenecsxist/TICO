package br.ueg.tico.formulario;

import br.ueg.tico.modelo.Objetivo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Dados digitados na tela de cadastro. O Spring preenche este objeto
 * sozinho a partir dos campos do formulário (o "name" de cada campo é
 * igual ao nome de um atributo daqui).
 *
 * As anotações são as regras de validação: o controller usa @Valid e o
 * Spring confere cada uma antes de deixar o cadastro seguir.
 */
public class CadastroForm {

    @NotBlank(message = "Informe seu nome completo.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    private String nome;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Digite um e-mail válido, como nome@exemplo.com.")
    @Size(max = 120, message = "E-mail muito longo.")
    private String email;

    @NotBlank(message = "Escolha seu câmpus.")
    private String campus;

    @NotBlank(message = "Escolha seu curso.")
    private String curso;

    @NotNull(message = "Escolha o que você procura no TICO.")
    private Objetivo objetivo;

    @NotBlank(message = "Crie uma senha.")
    @Size(min = 8, max = 72, message = "A senha deve ter pelo menos 8 caracteres.")
    private String senha;

    private String confirmarSenha;

    private List<String> skills = new ArrayList<>();

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public Objetivo getObjetivo() { return objetivo; }
    public void setObjetivo(Objetivo objetivo) { this.objetivo = objetivo; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getConfirmarSenha() { return confirmarSenha; }
    public void setConfirmarSenha(String confirmarSenha) { this.confirmarSenha = confirmarSenha; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
