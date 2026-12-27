package br.ueg.tico.controle;

import br.ueg.tico.formulario.ContaForm;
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

@Controller
public class ConfiguracoesController {

    private final UsuarioServico usuarioServico;

    public ConfiguracoesController(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }

    @GetMapping("/configuracoes")
    public String configuracoes(Model model) {
        ContaForm form = usuarioServico.formularioDaConta(usuarioServico.getUsuarioLogado());
        model.addAttribute("usuarioForm", form);
        model.addAttribute("configuracoes", form);   // os interruptores leem daqui
        return "configuracoes";
    }

    @PostMapping("/configuracoes/salvar")
    public String salvar(@Valid @ModelAttribute("usuarioForm") ContaForm form, BindingResult erros, Model model) {
        Usuario usuario = usuarioServico.getUsuarioLogado();
        if (!erros.hasErrors()) {
            try {
                usuarioServico.atualizarConta(usuario.getId(), form);
                return "redirect:/configuracoes?salvo";
            } catch (RegraNegocioException e) {
                erros.reject("regra", e.getMessage());
            }
        }
        model.addAttribute("configuracoes", form);
        return "configuracoes";   // volta para a tela mostrando os erros
    }
}
