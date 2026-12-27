package br.ueg.tico.controle;

import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.servico.CandidaturaServico;
import br.ueg.tico.servico.ProjetoServico;
import br.ueg.tico.servico.RegraNegocioException;
import br.ueg.tico.servico.UsuarioServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Candidaturas: enviar (estudante), ver as suas (estudante) e o painel
 * onde o coordenador aceita ou recusa.
 *
 * Depois de cada POST o controller responde com redirect (padrão
 * Post/Redirect/Get): assim, apertar F5 não envia o formulário de novo.
 * O RedirectAttributes leva uma mensagem ("aviso") para a próxima página.
 */
@Controller
public class CandidaturaController {

    private final CandidaturaServico candidaturaServico;
    private final ProjetoServico projetoServico;
    private final UsuarioServico usuarioServico;

    public CandidaturaController(CandidaturaServico candidaturaServico, ProjetoServico projetoServico,
                                 UsuarioServico usuarioServico) {
        this.candidaturaServico = candidaturaServico;
        this.projetoServico = projetoServico;
        this.usuarioServico = usuarioServico;
    }

    @PostMapping("/projeto/{id}/candidatura")
    public String candidatar(@PathVariable("id") Long idProjeto,
                             @RequestParam(name = "vagaId") Long idVaga,
                             @RequestParam(name = "mensagem", defaultValue = "") String mensagem,
                             RedirectAttributes avisos) {
        try {
            candidaturaServico.candidatar(usuarioServico.getUsuarioLogado().getId(), idProjeto, idVaga, mensagem);
            avisos.addFlashAttribute("aviso", "Candidatura enviada! Você será avisado pelo sino quando o coordenador responder.");
        } catch (RegraNegocioException e) {
            avisos.addFlashAttribute("aviso", e.getMessage());
        }
        return "redirect:/projeto/" + idProjeto + "#vagas";
    }

    @GetMapping("/candidaturas")
    public String minhas(Model model) {
        model.addAttribute("candidaturas", candidaturaServico.listarDoEstudante(usuarioServico.getUsuarioLogado()));
        return "minhas-candidaturas";
    }

    /** Painel do coordenador: todas as candidaturas de um projeto. */
    @GetMapping("/projeto/{id}/candidaturas")
    public String painel(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioServico.getUsuarioLogado();
        Projeto projeto = projetoServico.buscarParaGerenciar(id, usuario);
        model.addAttribute("projeto", projeto);
        model.addAttribute("candidaturas", candidaturaServico.listarDoProjeto(projeto));
        model.addAttribute("pendentes", candidaturaServico.contarPendentes(projeto));
        return "candidaturas-projeto";
    }

    @PostMapping("/candidaturas/{id}/aceitar")
    public String aceitar(@PathVariable("id") Long id, RedirectAttributes avisos) {
        return responder(id, true, avisos);
    }

    @PostMapping("/candidaturas/{id}/recusar")
    public String recusar(@PathVariable("id") Long id, RedirectAttributes avisos) {
        return responder(id, false, avisos);
    }

    private String responder(Long id, boolean aceitar, RedirectAttributes avisos) {
        Usuario coordenador = usuarioServico.getUsuarioLogado();
        try {
            var c = candidaturaServico.responder(id, aceitar, coordenador);
            avisos.addFlashAttribute("aviso", aceitar
                    ? c.getEstudante().getNome() + " agora faz parte da equipe!"
                    : "Candidatura recusada. " + c.getEstudante().getPrimeiroNome() + " foi avisado(a).");
            return "redirect:/projeto/" + c.getProjeto().getId() + "/candidaturas";
        } catch (RegraNegocioException e) {
            avisos.addFlashAttribute("aviso", e.getMessage());
            return "redirect:/meus-projetos";
        }
    }
}
