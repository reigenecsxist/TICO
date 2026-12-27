package br.ueg.tico.servico;

import br.ueg.tico.dados.Catalogos;
import br.ueg.tico.formulario.ProjetoForm;
import br.ueg.tico.formulario.VagaForm;
import br.ueg.tico.modelo.Habilidade;
import br.ueg.tico.modelo.MembroEquipe;
import br.ueg.tico.modelo.Participacao;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.modelo.Vaga;
import br.ueg.tico.repositorio.CandidaturaRepositorio;
import br.ueg.tico.repositorio.ProjetoRepositorio;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Regras sobre projetos: listar, publicar, editar e excluir.
 * Só quem coordena o projeto pode editar ou excluir.
 */
@Service
public class ProjetoServico {

    private final ProjetoRepositorio repositorio;
    private final CandidaturaRepositorio candidaturas;
    private final UsuarioRepositorio usuarios;

    public ProjetoServico(ProjetoRepositorio repositorio, CandidaturaRepositorio candidaturas,
                          UsuarioRepositorio usuarios) {
        this.repositorio = repositorio;
        this.candidaturas = candidaturas;
        this.usuarios = usuarios;
    }

    public List<Projeto> listar() {
        return repositorio.findAllByOrderByIdAsc();
    }

    /** Busca pelo id; se não existir, o Spring mostra a página 404. */
    public Projeto buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado"));
    }

    /** Busca o projeto conferindo se o usuário é o coordenador; se não for, página 403. */
    public Projeto buscarParaGerenciar(Long id, Usuario usuario) {
        Projeto projeto = buscar(id);
        if (!projeto.isCoordenadoPor(usuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só quem coordena o projeto pode fazer isso");
        }
        return projeto;
    }

    public List<Projeto> listarDoCoordenador(Usuario usuario) {
        return repositorio.findByCoordenadorOrderByIdDesc(usuario);
    }

    /** Projetos do widget "Projetos em Alta": por enquanto, os que têm mais vagas abertas. */
    public List<Projeto> listarEmAlta(int quantidade) {
        List<Projeto> projetos = new ArrayList<>(listar());
        projetos.sort((a, b) -> b.getTotalVagas() - a.getTotalVagas());
        return projetos.subList(0, Math.min(quantidade, projetos.size()));
    }

    /* ---------------------------------------------------------------
     * Publicar, editar e excluir
     * --------------------------------------------------------------- */

    @Transactional
    public Projeto publicar(ProjetoForm form, Usuario coordenador) {
        if (!coordenador.isRecrutador()) {
            throw new RegraNegocioException("Para publicar projetos, mude sua conta para o modo \"montar equipe\" em Configurações.");
        }
        Projeto projeto = new Projeto(form.getTitulo().trim(), form.getCategoria(), Catalogos.iconeDaCategoria(form.getCategoria()));
        projeto.setCoordenador(coordenador);
        projeto.setLider(coordenador.getNome(), coordenador.getNome(), coordenador.getCampus(), coordenador.getAvatarUrl());
        projeto.getEquipe().add(new MembroEquipe(coordenador.getNome(), "Coordenação", "",
                coordenador.getCursoComPeriodo() + " • " + coordenador.getCampus(), coordenador.getAvatarUrl()));
        copiarDados(form, projeto);
        for (VagaForm v : form.getVagas()) {
            projeto.adicionarVaga(new Vaga(v.getTitulo().trim(), textoOuPadrao(v.getCargaHoraria(), "Carga horária a combinar"),
                    v.getQuantidade(), v.getDescricao()));
            projeto.getVagas().get(projeto.getVagas().size() - 1).getHabilidades()
                    .addAll(Catalogos.habilidadesDoTexto(v.getHabilidades()));
        }
        return repositorio.save(projeto);
    }

    @Transactional
    public void atualizar(Long id, ProjetoForm form, Usuario usuario) {
        Projeto projeto = buscarParaGerenciar(id, usuario);
        copiarDados(form, projeto);

        // vagas que continuam no formulário (pelo id)
        Set<Long> idsMantidos = new HashSet<>();
        for (VagaForm v : form.getVagas()) {
            if (v.getId() != null) idsMantidos.add(v.getId());
        }
        // vagas que saíram do formulário: só podem sair se ninguém se candidatou
        for (Vaga existente : new ArrayList<>(projeto.getVagas())) {
            if (!idsMantidos.contains(existente.getId())) {
                if (candidaturas.existsByVaga(existente)) {
                    throw new RegraNegocioException("A vaga \"" + existente.getTitulo() + "\" já recebeu candidaturas e não pode ser removida. "
                            + "Para parar de receber candidatos, coloque a quantidade em 0.");
                }
                projeto.getVagas().remove(existente);   // orphanRemoval apaga do banco
            }
        }
        // atualiza as que ficaram e cria as novas
        for (VagaForm v : form.getVagas()) {
            List<Habilidade> habilidades = Catalogos.habilidadesDoTexto(v.getHabilidades());
            String carga = textoOuPadrao(v.getCargaHoraria(), "Carga horária a combinar");
            Vaga vaga = v.getId() == null ? null : projeto.buscarVaga(v.getId());
            if (vaga == null) {
                vaga = new Vaga(v.getTitulo().trim(), carga, v.getQuantidade(), v.getDescricao());
                vaga.getHabilidades().addAll(habilidades);
                projeto.adicionarVaga(vaga);
            } else {
                vaga.atualizar(v.getTitulo().trim(), carga, v.getQuantidade(), v.getDescricao(), habilidades);
            }
        }
    }

    /** Apaga o projeto, as candidaturas dele e as participações que apontam para ele. */
    @Transactional
    public void excluir(Long id, Usuario usuario) {
        Projeto projeto = buscarParaGerenciar(id, usuario);
        candidaturas.deleteByProjeto(projeto);
        for (Usuario participante : usuarios.buscarParticipantesDe(projeto)) {
            participante.getParticipacoes().removeIf(p -> p.getProjeto().getId().equals(projeto.getId()));
        }
        repositorio.delete(projeto);
    }

    /** Preenche o formulário de edição com os dados atuais do projeto. */
    public ProjetoForm formularioDoProjeto(Projeto projeto) {
        ProjetoForm form = new ProjetoForm();
        form.setTitulo(projeto.getTitulo());
        form.setCategoria(projeto.getCategoria());
        form.setCampus(Catalogos.slugDoCampus(projeto.getCampus()));
        form.setResumo(projeto.getResumo());
        form.setDescricao(projeto.getDescricao());
        form.setSobre(String.join("\n\n", projeto.getParagrafos()));
        form.setEdital(projeto.getEdital());
        form.setVigencia(projeto.getVigencia());
        form.setCompetencias(Catalogos.textoDasHabilidades(projeto.getCompetencias()));
        form.setVagasAbertas(projeto.isVagasAbertas());
        form.setEmAnalise(projeto.isEmAnalise());
        for (Vaga vaga : projeto.getVagas()) {
            VagaForm v = new VagaForm();
            v.setId(vaga.getId());
            v.setTitulo(vaga.getTitulo());
            v.setCargaHoraria(vaga.getCargaHoraria());
            v.setQuantidade(vaga.getQuantidade());
            v.setDescricao(vaga.getDescricao());
            v.setHabilidades(Catalogos.textoDasHabilidades(vaga.getHabilidades()));
            form.getVagas().add(v);
        }
        return form;
    }

    /** Projeto novo começa com uma vaga em branco para o coordenador preencher. */
    public ProjetoForm formularioNovo() {
        ProjetoForm form = new ProjetoForm();
        form.getVagas().add(new VagaForm());
        return form;
    }

    /** Coloca o estudante aprovado na equipe e na linha do tempo dele. */
    void incluirNaEquipe(Projeto projeto, Usuario estudante, String papel) {
        projeto.getEquipe().add(new MembroEquipe(estudante.getNome(), papel, "u-fundo-aberto",
                estudante.getCursoComPeriodo() + " • " + estudante.getCampus(), estudante.getAvatarUrl()));
        estudante.getParticipacoes().add(new Participacao(projeto, papel, "Em andamento", false,
                "Entrou pelo TICO • " + projeto.getCategoria()));
    }

    private void copiarDados(ProjetoForm form, Projeto projeto) {
        projeto.setTitulo(form.getTitulo().trim());
        projeto.setCategoria(form.getCategoria(), Catalogos.iconeDaCategoria(form.getCategoria()));
        projeto.setCampus(Catalogos.nomeDoCampus(form.getCampus()));
        projeto.setResumo(form.getResumo().trim());
        projeto.setDescricao(form.getDescricao().trim());
        projeto.setEdital(vazioParaNulo(form.getEdital()));
        projeto.setVigencia(textoOuPadrao(form.getVigencia(), "A definir"));
        projeto.setVagasAbertas(form.isVagasAbertas());
        projeto.setEmAnalise(form.isEmAnalise());

        projeto.getParagrafos().clear();
        if (form.getSobre() != null) {
            for (String paragrafo : form.getSobre().split("\\r?\\n\\s*\\r?\\n")) {
                if (!paragrafo.isBlank()) projeto.getParagrafos().add(paragrafo.trim());
            }
        }

        List<Habilidade> competencias = Catalogos.habilidadesDoTexto(form.getCompetencias());
        projeto.getCompetencias().clear();
        projeto.getCompetencias().addAll(competencias);
        projeto.getHabilidades().clear();
        projeto.getHabilidades().addAll(competencias.subList(0, Math.min(3, competencias.size())));   // as 3 primeiras vão para o card
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private static String textoOuPadrao(String texto, String padrao) {
        return texto == null || texto.isBlank() ? padrao : texto.trim();
    }
}
