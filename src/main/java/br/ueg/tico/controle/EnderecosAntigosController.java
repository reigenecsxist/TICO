package br.ueg.tico.controle;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Antes do Spring, as telas eram abertas como arquivos (feed.html,
 * perfil.html...). Este controller manda esses endereços antigos para as
 * rotas novas, para links e favoritos antigos continuarem funcionando.
 */
@Controller
public class EnderecosAntigosController {

    private static final Map<String, String> ROTAS = Map.of(
            "feed", "/feed",
            "perfil", "/perfil",
            "explorar", "/explorar",
            "talentos", "/talentos",
            "editais-eventos", "/editais",
            "configuracoes", "/configuracoes",
            "projeto-detalhes", "/projeto/1",
            "login", "/login",
            "cadastro", "/cadastro");

    @GetMapping("/{pagina}.html")
    public String redirecionar(@PathVariable("pagina") String pagina) {
        String rota = ROTAS.get(pagina);
        return rota == null ? "redirect:/feed" : "redirect:" + rota;
    }
}
