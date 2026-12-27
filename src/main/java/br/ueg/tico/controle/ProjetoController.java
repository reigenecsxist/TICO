package br.ueg.tico.controle;

import br.ueg.tico.formulario.ProjetoForm;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.servico.CandidaturaServico;
import br.ueg.tico.servico.ProjetoServico;
import br.ueg.tico.servico.RegraNegocioException;
import br.ueg.tico.servico.UsuarioServico;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Página do projeto, "Meus Projetos" e o formulário de publicar/editar.
 */
@Controller
public class ProjetoController {

    private final ProjetoServico projetoServico;
    private final CandidaturaServico candidaturaServico;
    private final UsuarioServico usuarioServico;

    public ProjetoController(ProjetoServico projetoServico, CandidaturaServico candidaturaServico,
                             UsuarioServico usuarioServico) {
        this.projetoServico = projetoServico;
        this.candidaturaServico = candidaturaServico;
        this.usuarioServico = usuarioServico;
    }

    /** /projeto/1, /projeto/2... O número no endereço chega no parâmetro id. */
    @GetMapping("/projeto/{id}")
    public String detalhes(@PathVariable("id") Long id, Model model) {
        Projeto projeto = projetoServico.buscar(id);
        Usuario usuario = usuarioServico.getUsuarioLogado();
        boolean coordenador = projeto.isCoordenadoPor(usuario);

        model.addAttribute("projeto", projeto);
        model.addAttribute("ehCoordenador", coordenador);
        // só quem está no modo "participar" e não é o dono vê o botão de candidatura
        model.addAttribute("podeCandidatar", !coordenador && !usuario.isRecrutador());
        model.addAttribute("vagasCandidatadas", candidaturaServico.vagasJaCandidatadas(usuario, projeto));
        model.addAttribute("candidaturasPendentes", coordenador ? candidaturaServico.contarPendentes(projeto) : 0);
        return "projeto-detalhes";
    }

    /** Projetos que o usuário logado coordena, com a contagem de candidaturas. */
    @GetMapping("/meus-projetos")
    public String meusProjetos(Model model) {
        Usuario usuario = usuarioServico.getUsuarioLogado();
        List<Projeto> projetos = projetoServico.listarDoCoordenador(usuario);
        Map<Long, Long> pendentes = new LinkedHashMap<>();
        Map<Long, Long> total = new LinkedHashMap<>();
        for (Projeto p : projetos) {
            pendentes.put(p.getId(), candidaturaServico.contarPendentes(p));
            total.put(p.getId(), candidaturaServico.contarTodas(p));
        }
        model.addAttribute("projetos", projetos);
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("totalCandidaturas", total);
        return "meus-projetos";
    }

    /* ---------------------------------------------------------------
     * Publicar projeto
     * --------------------------------------------------------------- */

    @GetMapping("/projetos/novo")
    public String novo(Model model, RedirectAttributes avisos) {
        if (!usuarioServico.getUsuarioLogado().isRecrutador()) {
            avisos.addFlashAttribute("aviso", "Para publicar projetos, mude sua conta para \"montar equipe\" em Configurações.");
            return "redirect:/meus-projetos";
        }
        model.addAttribute("projetoForm", projetoServico.formularioNovo());
        model.addAttribute("editando", false);
        return "projeto-form";
    }

    @PostMapping("/projetos/novo")
    public String publicar(@Valid @ModelAttribute("projetoForm") ProjetoForm form, BindingResult erros,
                           Model model, RedirectAttributes avisos) {
        model.addAttribute("editando", false);
        if (erros.hasErrors()) {
            return "projeto-form";
        }
        try {
            Projeto projeto = projetoServico.publicar(form, usuarioServico.getUsuarioLogado());
            avisos.addFlashAttribute("aviso", "Projeto publicado! Ele já aparece em Explorar Projetos.");
            return "redirect:/projeto/" + projeto.getId();
        } catch (RegraNegocioException e) {
            erros.reject("regra", e.getMessage());
            return "projeto-form";
        }
    }

    /* ---------------------------------------------------------------
     * Editar e excluir (só o coordenador)
     * --------------------------------------------------------------- */

    @GetMapping("/projeto/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {
        Projeto projeto = projetoServico.buscarParaGerenciar(id, usuarioServico.getUsuarioLogado());
        model.addAttribute("projetoForm", projetoServico.formularioDoProjeto(projeto));
        model.addAttribute("projetoId", id);
        model.addAttribute("editando", true);
        return "projeto-form";
    }

    @PostMapping("/projeto/{id}/editar")
    public String salvarEdicao(@PathVariable("id") Long id, @Valid @ModelAttribute("projetoForm") ProjetoForm form,
                               BindingResult erros, Model model, RedirectAttributes avisos) {
        model.addAttribute("projetoId", id);
        model.addAttribute("editando", true);
        if (erros.hasErrors()) {
            return "projeto-form";
        }
        try {
            projetoServico.atualizar(id, form, usuarioServico.getUsuarioLogado());
            avisos.addFlashAttribute("aviso", "Alterações salvas.");
            return "redirect:/projeto/" + id;
        } catch (RegraNegocioException e) {
            erros.reject("regra", e.getMessage());
            return "projeto-form";
        }
    }

    @PostMapping("/projeto/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes avisos) {
        projetoServico.excluir(id, usuarioServico.getUsuarioLogado());
        avisos.addFlashAttribute("aviso", "Projeto excluído.");
        return "redirect:/meus-projetos";
    }
}
