package br.ueg.tico.controle;

import br.ueg.tico.servico.EditalServico;
import br.ueg.tico.servico.PostServico;
import br.ueg.tico.servico.ProjetoServico;
import br.ueg.tico.servico.UsuarioServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class FeedController {

    private final PostServico postServico;
    private final UsuarioServico usuarioServico;
    private final EditalServico editalServico;
    private final ProjetoServico projetoServico;

    public FeedController(PostServico postServico, UsuarioServico usuarioServico,
                          EditalServico editalServico, ProjetoServico projetoServico) {
        this.postServico = postServico;
        this.usuarioServico = usuarioServico;
        this.editalServico = editalServico;
        this.projetoServico = projetoServico;
    }

    /** /feed, /feed?sort=recentes ou /feed?sort=vagas */
    @GetMapping("/feed")
    public String feed(@RequestParam(name = "sort", defaultValue = "relevancia") String ordem, Model model) {
        model.addAttribute("ordem", ordem);
        model.addAttribute("publicacoes", postServico.listar(ordem));
        model.addAttribute("metricas", usuarioServico.calcularMetricas());
        model.addAttribute("editaisDestaque", editalServico.listarDestaques(3));
        model.addAttribute("recomendados", usuarioServico.listarRecomendados(3));
        model.addAttribute("projetosEmAlta", projetoServico.listarEmAlta(3));
        return "feed";
    }
}
