package br.ueg.tico.controle;

import br.ueg.tico.servico.UsuarioServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TalentoController {

    private final UsuarioServico usuarioServico;

    public TalentoController(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }

    /**
     * Banco de Talentos. Os filtros chegam pelo endereço
     * (/talentos?busca=java&campus=anapolis) e voltam para os campos
     * da tela, para o formulário continuar preenchido.
     * Quem esconde os cards que não combinam ainda é o JavaScript.
     */
    @GetMapping("/talentos")
    public String talentos(@RequestParam(name = "busca", defaultValue = "") String busca,
                           @RequestParam(name = "campus", defaultValue = "") String campus,
                           @RequestParam(name = "disponibilidade", defaultValue = "") String disponibilidade,
                           @RequestParam(name = "ordenacao", defaultValue = "match") String ordem,
                           Model model) {
        model.addAttribute("talentos", usuarioServico.listarTalentos());
        model.addAttribute("stats", usuarioServico.calcularEstatisticas());
        model.addAttribute("termoBusca", busca);
        model.addAttribute("campusSelecionado", campus);
        model.addAttribute("dispSelecionada", disponibilidade);
        model.addAttribute("ordemSelecionada", ordem);
        return "talentos";
    }

    /** Perfil público de outra pessoa (também usado pelo coordenador para ver um candidato). */
    @GetMapping("/talentos/{id}")
    public String perfilPublico(@PathVariable("id") Long id, Model model) {
        if (id.equals(usuarioServico.getUsuarioLogado().getId())) {
            return "redirect:/perfil";
        }
        model.addAttribute("talento", usuarioServico.buscarTalento(id));
        return "perfil-talento";
    }
}
