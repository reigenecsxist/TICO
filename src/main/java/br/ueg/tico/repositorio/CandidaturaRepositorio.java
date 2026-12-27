package br.ueg.tico.repositorio;

import br.ueg.tico.modelo.Candidatura;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.SituacaoCandidatura;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.modelo.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela "candidatura".
 */
public interface CandidaturaRepositorio extends JpaRepository<Candidatura, Long> {

    List<Candidatura> findByEstudanteOrderByEnviadaEmDesc(Usuario estudante);

    List<Candidatura> findByProjetoOrderByEnviadaEmDesc(Projeto projeto);

    boolean existsByEstudanteAndVaga(Usuario estudante, Vaga vaga);

    boolean existsByVaga(Vaga vaga);

    long countByProjetoAndSituacao(Projeto projeto, SituacaoCandidatura situacao);

    long countByProjeto(Projeto projeto);

    List<Candidatura> findByEstudanteAndProjeto(Usuario estudante, Projeto projeto);

    void deleteByProjeto(Projeto projeto);
}
