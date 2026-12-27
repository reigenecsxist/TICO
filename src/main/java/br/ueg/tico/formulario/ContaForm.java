package br.ueg.tico.formulario;

import br.ueg.tico.modelo.Objetivo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Tudo o que a tela de Configurações envia: dados do perfil, habilidades,
 * o modo da conta, as preferências (interruptores) e a troca de senha.
 * Os nomes dos interruptores são iguais aos da classe ConfiguracoesConta.
 */
public class ContaForm {

    /** Links opcionais: vazio ou começando com http(s):// */
    private static final String LINK = "^$|^https?://.+";

    @NotBlank(message = "Informe seu nome.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nome;

    @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
    private String cargo;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Digite um e-mail válido.")
    private String email;

    private String campus;

    @Size(max = 120, message = "Curso muito longo.")
    private String curso;          // "Sistemas para Internet (2º período)"

    @Size(max = 1000, message = "A biografia deve ter no máximo 1000 caracteres.")
    private String bio;

    @Size(max = 500, message = "Use no máximo 500 caracteres nas habilidades.")
    private String habilidades;    // "Java, Spring Boot, SQL"

    @NotNull(message = "Escolha o que você procura no TICO.")
    private Objetivo objetivo;

    @Pattern(regexp = LINK, message = "Digite o endereço completo, começando com https://.")
    private String github;
    @Pattern(regexp = LINK, message = "Digite o endereço completo, começando com https://.")
    private String linkedin;
    @Pattern(regexp = LINK, message = "Digite o endereço completo, começando com https://.")
    private String lattes;

    // interruptores (checkbox desmarcado não é enviado e fica false)
    private boolean visivelBancoTalentos;
    private boolean receberConvites;
    private boolean interesseBolsas;
    private boolean disponivelVoluntario;
    private boolean notificarEditais;
    private boolean notificarMatch;
    private boolean boletimSemanal;

    // troca de senha (opcional)
    private String senhaAtual;
    private String novaSenha;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getHabilidades() { return habilidades; }
    public void setHabilidades(String habilidades) { this.habilidades = habilidades; }
    public Objetivo getObjetivo() { return objetivo; }
    public void setObjetivo(Objetivo objetivo) { this.objetivo = objetivo; }
    public String getGithub() { return github; }
    public void setGithub(String github) { this.github = github; }
    public String getLinkedin() { return linkedin; }
    public void setLinkedin(String linkedin) { this.linkedin = linkedin; }
    public String getLattes() { return lattes; }
    public void setLattes(String lattes) { this.lattes = lattes; }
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
    public String getSenhaAtual() { return senhaAtual; }
    public void setSenhaAtual(String senhaAtual) { this.senhaAtual = senhaAtual; }
    public String getNovaSenha() { return novaSenha; }
    public void setNovaSenha(String novaSenha) { this.novaSenha = novaSenha; }
}
