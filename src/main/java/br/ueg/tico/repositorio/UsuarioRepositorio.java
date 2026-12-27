package br.ueg.tico.repositorio;

import br.ueg.tico.modelo.Objetivo;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela "usuario".
 *
 * É só uma interface: o Spring Data cria a classe sozinho quando o servidor
 * sobe. Os métodos herdados de JpaRepository (findAll, findById, save,
 * delete, count) já vêm prontos, e os de baixo são montados pelo NOME do
 * método: findByEmailIgnoreCase vira
 * "select ... from usuario where lower(email) = lower(?)".
 */
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findByObjetivo(Objetivo objetivo);

    /** Quem tem o projeto na linha do tempo (usado antes de excluir o projeto). Consulta escrita em JPQL. */
    @Query("select distinct u from Usuario u join u.participacoes p where p.projeto = :projeto")
    List<Usuario> buscarParticipantesDe(@Param("projeto") Projeto projeto);
}
