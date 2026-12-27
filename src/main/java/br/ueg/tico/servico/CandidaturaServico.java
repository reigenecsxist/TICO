package br.ueg.tico.servico;

import br.ueg.tico.modelo.Candidatura;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.SituacaoCandidatura;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.modelo.Vaga;
import br.ueg.tico.repositorio.CandidaturaRepositorio;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * O caminho completo de uma candidatura:
 * estudante se candidata -> coordenador recebe no sino -> aceita ou recusa
 * -> estudante recebe a resposta e, se aceito, entra na equipe.
 */
@Service
public class CandidaturaServico {

    private static final int TAMANHO_MINIMO_MENSAGEM = 20;

    private final CandidaturaRepositorio repositorio;
    private final ProjetoServico projetoServico;
    private final NotificacaoServico notificacaoServico;
    private final UsuarioRepositorio usuarios;

    public CandidaturaServico(CandidaturaRepositorio repositorio, ProjetoServico projetoServico,
                              NotificacaoServico notificacaoServico, UsuarioRepositorio usuarios) {
        this.repositorio = repositorio;
        this.projetoServico = projetoServico;
        this.notificacaoServico = notificacaoServico;
        this.usuarios = usuarios;
    }

    @Transactional
    public Candidatura candidatar(Long idUsuario, Long idProjeto, Long idVaga, String mensagem) {
        Usuario estudante = usuarios.findById(idUsuario).orElseThrow();
        Projeto projeto = projetoServico.buscar(idProjeto);
        Vaga vaga = projeto.buscarVaga(idVaga);

        if (vaga == null) {
            throw new RegraNegocioException("Esta vaga não existe mais.");
        }
        if (estudante.isRecrutador()) {
            throw new RegraNegocioException("Sua conta está no modo \"montar equipe\". Para se candidatar, mude para \"participar de projetos\" em Configurações.");
        }
        if (projeto.isCoordenadoPor(estudante)) {
            throw new RegraNegocioException("Você coordena este projeto e não pode se candidatar a ele.");
        }
        if (!projeto.isAceitaCandidaturas() || vaga.getQuantidade() == 0) {
            throw new RegraNegocioException("Este projeto não está recebendo candidaturas para esta vaga agora.");
        }
        if (repositorio.existsByEstudanteAndVaga(estudante, vaga)) {
            throw new RegraNegocioException("Você já se candidatou a esta vaga.");
        }
        String texto = mensagem == null ? "" : mensagem.trim();
        if (texto.length() < TAMANHO_MINIMO_MENSAGEM) {
            throw new RegraNegocioException("Escreva pelo menos " + TAMANHO_MINIMO_MENSAGEM + " caracteres na mensagem ao orientador.");
        }
        if (texto.length() > 1000) {
            texto = texto.substring(0, 1000);
        }

        int afinidade = Afinidade.calcular(vaga.getNomesHabilidades(), estudante.getNomesHabilidades());
        Candidatura candidatura = repositorio.save(new Candidatura(estudante, vaga, texto, afinidade));

        if (projeto.getCoordenador() != null) {
            notificacaoServico.notificar(projeto.getCoordenador(), "convite", "fa-solid fa-user-plus",
                    estudante.getNome() + " se candidatou à vaga " + vaga.getTitulo() + " (" + afinidade + "% de afinidade).",
                    "/projeto/" + projeto.getId() + "/candidaturas");
        }
        return candidatura;
    }

    /** Aceitar ou recusar. Só o coordenador do projeto, e só candidaturas ainda sem resposta. */
    @Transactional
    public Candidatura responder(Long idCandidatura, boolean aceitar, Usuario coordenador) {
        Candidatura c = repositorio.findById(idCandidatura)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada"));
        Projeto projeto = c.getProjeto();
        if (!projeto.isCoordenadoPor(coordenador)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só quem coordena o projeto pode responder");
        }
        if (!c.isPendente()) {
            throw new RegraNegocioException("Esta candidatura já foi respondida.");
        }
        if (aceitar && c.getVaga().getQuantidade() == 0) {
            throw new RegraNegocioException("A vaga " + c.getVaga().getTitulo() + " já está preenchida. Aumente a quantidade na edição do projeto para aceitar mais gente.");
        }

        c.responder(aceitar);
        Usuario estudante = c.getEstudante();
        if (aceitar) {
            c.getVaga().ocuparUmaVaga();
            projetoServico.incluirNaEquipe(projeto, estudante, c.getVaga().getTitulo());
            notificacaoServico.notificar(estudante, "vaga", "fa-solid fa-hands-clapping",
                    "Sua candidatura para " + c.getVaga().getTitulo() + " em " + projeto.getTitulo() + " foi aceita! Bem-vindo(a) à equipe.",
                    "/projeto/" + projeto.getId());
        } else {
            notificacaoServico.notificar(estudante, "prazo", "fa-solid fa-envelope-open-text",
                    "Sua candidatura para " + c.getVaga().getTitulo() + " em " + projeto.getTitulo() + " não foi aprovada desta vez.",
                    "/candidaturas");
        }
        return c;
    }

    public List<Candidatura> listarDoEstudante(Usuario estudante) {
        return repositorio.findByEstudanteOrderByEnviadaEmDesc(estudante);
    }

    public List<Candidatura> listarDoProjeto(Projeto projeto) {
        return repositorio.findByProjetoOrderByEnviadaEmDesc(projeto);
    }

    public long contarPendentes(Projeto projeto) {
        return repositorio.countByProjetoAndSituacao(projeto, SituacaoCandidatura.ENVIADA);
    }

    public long contarTodas(Projeto projeto) {
        return repositorio.countByProjeto(projeto);
    }

    /** Ids das vagas deste projeto em que o usuário já se candidatou (para trocar o botão por "Candidatura enviada"). */
    public Set<Long> vagasJaCandidatadas(Usuario usuario, Projeto projeto) {
        Set<Long> ids = new HashSet<>();
        for (Candidatura c : repositorio.findByEstudanteAndProjeto(usuario, projeto)) {
            ids.add(c.getVaga().getId());
        }
        return ids;
    }
}
