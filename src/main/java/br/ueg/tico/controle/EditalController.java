package br.ueg.tico.controle;

import br.ueg.tico.servico.EditalServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EditalController {

    private final EditalServico editalServico;

    public EditalController(EditalServico editalServico) {
        this.editalServico = editalServico;
    }

    /** /editais ou /editais?tipo=bolsas (o filtro por tipo é aplicado pelo JavaScript). */
    @GetMapping("/editais")
    public String editais(@RequestParam(name = "tipo", defaultValue = "todos") String tipo, Model model) {
        model.addAttribute("editais", editalServico.listar());
        model.addAttribute("contadores", editalServico.contarPorTipo());
        model.addAttribute("editalUrgente", editalServico.buscarMaisUrgente());
        model.addAttribute("tipoSelecionado", tipo);
        return "editais-eventos";
    }
}
