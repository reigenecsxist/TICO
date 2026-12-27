package br.ueg.tico.repositorio;

import br.ueg.tico.modelo.Notificacao;
import br.ueg.tico.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela "notificacao". Cada usuário só vê as suas.
 */
public interface NotificacaoRepositorio extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByDestinatarioOrderByCriadaEmDesc(Usuario destinatario);

    long countByDestinatarioAndLidaFalse(Usuario destinatario);
}
