package br.ueg.tico.controle;

import br.ueg.tico.servico.ProjetoServico;
import br.ueg.tico.servico.UsuarioServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExplorarController {

    private final ProjetoServico projetoServico;
    private final UsuarioServico usuarioServico;

    public ExplorarController(ProjetoServico projetoServico, UsuarioServico usuarioServico) {
        this.projetoServico = projetoServico;
        this.usuarioServico = usuarioServico;
    }

    @GetMapping("/explorar")
    public String explorar(Model model) {
        model.addAttribute("projetos", projetoServico.listar());
        model.addAttribute("talentos", usuarioServico.listarRecomendados(6));
        return "explorar";
    }
}
