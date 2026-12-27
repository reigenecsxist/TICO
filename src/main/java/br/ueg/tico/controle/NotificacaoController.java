package br.ueg.tico.controle;

import br.ueg.tico.servico.NotificacaoServico;
import br.ueg.tico.servico.UsuarioServico;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Página "Ver todas" do painel de notificações (a lista vem do DadosGlobais)
 * e as duas rotas que o JavaScript chama com fetch para marcar como lida.
 */
@Controller
public class NotificacaoController {

    private final NotificacaoServico notificacaoServico;
    private final UsuarioServico usuarioServico;

    public NotificacaoController(NotificacaoServico notificacaoServico, UsuarioServico usuarioServico) {
        this.notificacaoServico = notificacaoServico;
        this.usuarioServico = usuarioServico;
    }

    @GetMapping("/notificacoes")
    public String notificacoes() {
        return "notificacoes";
    }

    /** Responde "204 No Content": deu certo e não há página para mostrar (quem chamou foi o fetch). */
    @PostMapping("/notificacoes/{id}/lida")
    public ResponseEntity<Void> marcarComoLida(@PathVariable("id") Long id) {
        notificacaoServico.marcarComoLida(id, usuarioServico.getUsuarioLogado());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/notificacoes/lidas")
    public ResponseEntity<Void> marcarTodas() {
        notificacaoServico.marcarTodasComoLidas(usuarioServico.getUsuarioLogado());
        return ResponseEntity.noContent().build();
    }
}
