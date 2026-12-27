package br.ueg.tico.controle;

import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.servico.NotificacaoServico;
import br.ueg.tico.servico.UsuarioServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Perfil do usuário logado e o currículo gerado a partir dele.
 */
@Controller
public class PerfilController {

    private final UsuarioServico usuarioServico;
    private final NotificacaoServico notificacaoServico;

    public PerfilController(UsuarioServico usuarioServico, NotificacaoServico notificacaoServico) {
        this.usuarioServico = usuarioServico;
        this.notificacaoServico = notificacaoServico;
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        Usuario usuario = usuarioServico.getUsuarioLogado();
        model.addAttribute("usuario", usuario);
        model.addAttribute("projetos", usuario.getParticipacoes());
        model.addAttribute("avisosComunidade", notificacaoServico.listarAvisos());
        return "perfil";
    }

    @GetMapping("/perfil/curriculo")
    public String curriculo(Model model) {
        model.addAttribute("usuario", usuarioServico.getUsuarioLogado());
        return "curriculo";
    }
}
