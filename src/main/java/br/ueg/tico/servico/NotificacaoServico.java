package br.ueg.tico.servico;

import br.ueg.tico.modelo.AvisoComunidade;
import br.ueg.tico.modelo.Notificacao;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.repositorio.AvisoRepositorio;
import br.ueg.tico.repositorio.NotificacaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Notificações do sino (uma lista para cada usuário) e avisos da comunidade.
 */
@Service
public class NotificacaoServico {

    private final NotificacaoRepositorio notificacoes;
    private final AvisoRepositorio avisos;

    public NotificacaoServico(NotificacaoRepositorio notificacoes, AvisoRepositorio avisos) {
        this.notificacoes = notificacoes;
        this.avisos = avisos;
    }

    public List<Notificacao> listar(Usuario usuario) {
        return notificacoes.findByDestinatarioOrderByCriadaEmDesc(usuario);
    }

    public long contarNaoLidas(Usuario usuario) {
        return notificacoes.countByDestinatarioAndLidaFalse(usuario);
    }

    /** Cria um aviso no sino de alguém (candidatura recebida, resposta...). */
    @Transactional
    public void notificar(Usuario destinatario, String tipo, String icone, String texto, String link) {
        notificacoes.save(new Notificacao(destinatario, tipo, icone, texto, link));
    }

    /** Marca como lida, mas só se a notificação for mesmo do usuário. */
    @Transactional
    public void marcarComoLida(Long idNotificacao, Usuario usuario) {
        notificacoes.findById(idNotificacao)
                .filter(n -> n.getDestinatario().getId().equals(usuario.getId()))
                .ifPresent(n -> n.setLida(true));
    }

    @Transactional
    public void marcarTodasComoLidas(Usuario usuario) {
        for (Notificacao n : listar(usuario)) {
            n.setLida(true);
        }
    }

    public List<AvisoComunidade> listarAvisos() {
        return avisos.findAll();
    }
}
