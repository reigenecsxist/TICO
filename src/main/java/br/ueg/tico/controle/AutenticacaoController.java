package br.ueg.tico.controle;

import br.ueg.tico.configuracao.SessaoUsuario;
import br.ueg.tico.formulario.CadastroForm;
import br.ueg.tico.modelo.Objetivo;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.servico.RegraNegocioException;
import br.ueg.tico.servico.UsuarioServico;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Login, saída e cadastro. Estas são as únicas rotas abertas para quem
 * não entrou (ver ConfiguracaoWeb).
 */
@Controller
public class AutenticacaoController {

    private final UsuarioServico usuarioServico;
    private final SessaoUsuario sessao;

    public AutenticacaoController(UsuarioServico usuarioServico, SessaoUsuario sessao) {
        this.usuarioServico = usuarioServico;
        this.sessao = sessao;
    }

    @GetMapping("/")
    public String inicio() {
        return sessao.talvez().isPresent() ? "redirect:/feed" : "redirect:/login";
    }

    @GetMapping("/login")
    public String login(Model model) {
        if (sessao.talvez().isPresent()) {
            return "redirect:/feed";   // quem já entrou não precisa ver o login de novo
        }
        // números de verdade no painel da esquerda (talentos, câmpus, disponíveis agora)
        model.addAttribute("stats", usuarioServico.calcularEstatisticas());
        return "login";   // templates/login.html
    }

    /** Os nomes "username" e "password" vêm dos campos do formulário de login. */
    @PostMapping("/login")
    public String entrar(@RequestParam(name = "username", defaultValue = "") String email,
                         @RequestParam(name = "password", defaultValue = "") String senha) {
        Optional<Usuario> usuario = usuarioServico.autenticar(email, senha);
        if (usuario.isEmpty()) {
            return "redirect:/login?error";
        }
        sessao.entrar(usuario.get());
        return "redirect:/feed";
    }

    @GetMapping("/logout")
    public String sair() {
        sessao.sair();
        return "redirect:/login?logout";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        // objeto vazio que o th:object="${usuarioCadastro}" do formulário vai preencher
        CadastroForm form = new CadastroForm();
        form.setObjetivo(Objetivo.PARTICIPAR);
        model.addAttribute("usuarioCadastro", form);
        return "cadastro";
    }

    /**
     * @Valid confere as regras do CadastroForm; os erros ficam no BindingResult.
     * Com erro, a própria tela volta com as mensagens e com o que foi digitado.
     */
    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("usuarioCadastro") CadastroForm form, BindingResult erros) {
        if (form.getSenha() != null && !form.getSenha().equals(form.getConfirmarSenha())) {
            erros.rejectValue("confirmarSenha", "diferente", "As senhas não são iguais.");
        }
        if (erros.hasErrors()) {
            return "cadastro";
        }
        try {
            Usuario novo = usuarioServico.cadastrar(form);
            sessao.entrar(novo);   // já entra direto, sem precisar fazer login
            return "redirect:/feed?bemvindo";
        } catch (RegraNegocioException e) {
            erros.rejectValue("email", "duplicado", e.getMessage());
            return "cadastro";
        }
    }
}
