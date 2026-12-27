package br.ueg.tico.repositorio;

import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela "projeto" (as vagas vêm junto pelo relacionamento).
 */
public interface ProjetoRepositorio extends JpaRepository<Projeto, Long> {

    List<Projeto> findAllByOrderByIdAsc();

    List<Projeto> findByCoordenadorOrderByIdDesc(Usuario coordenador);

    boolean existsByCoordenador(Usuario coordenador);
}
