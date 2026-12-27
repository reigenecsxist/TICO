package br.ueg.tico;

import br.ueg.tico.modelo.Candidatura;
import br.ueg.tico.modelo.Projeto;
import br.ueg.tico.modelo.SituacaoCandidatura;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.modelo.Vaga;
import br.ueg.tico.repositorio.CandidaturaRepositorio;
import br.ueg.tico.repositorio.NotificacaoRepositorio;
import br.ueg.tico.repositorio.ProjetoRepositorio;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * O ciclo principal do MVP, de ponta a ponta:
 * coordenador publica -> estudante se candidata -> coordenador aceita ou recusa.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoMvpTest {

    private static final String MENSAGEM = "Tenho experiência com Java e Spring Boot e quero ajudar na API.";

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepositorio usuarios;
    @Autowired private ProjetoRepositorio projetos;
    @Autowired private CandidaturaRepositorio candidaturas;
    @Autowired private NotificacaoRepositorio notificacoes;

    private Projeto estufa() {
        return projetos.findById(1L).orElseThrow();   // coordenado pelo Ricardo
    }

    private Vaga vagaBackend() {
        return estufa().getVagas().get(0);
    }

    private MockHttpSession gabriel() {
        return Sessoes.de(usuarios, Sessoes.GABRIEL);
    }

    private MockHttpSession ricardo() {
        return Sessoes.de(usuarios, Sessoes.RICARDO);
    }

    private void candidatarGabriel() throws Exception {
        mvc.perform(post("/projeto/1/candidatura").session(gabriel())
                        .param("vagaId", vagaBackend().getId().toString()).param("mensagem", MENSAGEM))
                .andExpect(redirectedUrl("/projeto/1#vagas"))
                .andExpect(flash().attribute("aviso", containsString("Candidatura enviada")));
    }

    @Test
    void cicloCompletoDeCandidaturaAceita() throws Exception {
        Usuario ricardo = usuarios.findByEmailIgnoreCase(Sessoes.RICARDO).orElseThrow();
        long notificacoesAntes = notificacoes.countByDestinatarioAndLidaFalse(ricardo);

        // 1. o estudante se candidata
        candidatarGabriel();
        List<Candidatura> lista = candidaturas.findByProjetoOrderByEnviadaEmDesc(estufa());
        assertEquals(1, lista.size());
        Candidatura c = lista.get(0);
        assertEquals(SituacaoCandidatura.ENVIADA, c.getSituacao());
        assertEquals(100, c.getAfinidade());   // Gabriel tem Java, Spring Boot e PostgreSQL (SQL)

        // 2. o coordenador recebe no sino e vê no painel
        assertEquals(notificacoesAntes + 1, notificacoes.countByDestinatarioAndLidaFalse(ricardo));
        mvc.perform(get("/projeto/1/candidaturas").session(ricardo()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gabriel de Moura")))
                .andExpect(content().string(containsString(MENSAGEM)));

        // 3. o estudante vê "Candidatura enviada" no lugar do botão e na lista dele
        mvc.perform(get("/projeto/1").session(gabriel())).andExpect(content().string(containsString("Candidatura enviada")));
        mvc.perform(get("/candidaturas").session(gabriel())).andExpect(content().string(containsString("Aguardando resposta")));

        // 4. o coordenador aceita
        int vagasAntes = vagaBackend().getQuantidade();
        mvc.perform(post("/candidaturas/" + c.getId() + "/aceitar").session(ricardo()))
                .andExpect(redirectedUrl("/projeto/1/candidaturas"));

        Candidatura respondida = candidaturas.findById(c.getId()).orElseThrow();
        assertEquals(SituacaoCandidatura.ACEITA, respondida.getSituacao());
        assertEquals(vagasAntes - 1, vagaBackend().getQuantidade());
        assertTrue(estufa().getEquipe().stream().anyMatch(m -> m.getNome().equals("Gabriel de Moura")
                && m.getPapel().equals(vagaBackend().getTitulo())));
        Usuario g = usuarios.findByEmailIgnoreCase(Sessoes.GABRIEL).orElseThrow();
        assertTrue(g.getParticipacoes().stream().anyMatch(p -> p.getPapel().equals(vagaBackend().getTitulo())));
        assertTrue(notificacoes.findByDestinatarioOrderByCriadaEmDesc(g).get(0).getTexto().contains("foi aceita"));

        // 5. não dá para responder duas vezes
        mvc.perform(post("/candidaturas/" + c.getId() + "/recusar").session(ricardo()))
                .andExpect(flash().attribute("aviso", containsString("já foi respondida")));
    }

    @Test
    void candidaturaRecusadaAvisaOEstudante() throws Exception {
        candidatarGabriel();
        Candidatura c = candidaturas.findByProjetoOrderByEnviadaEmDesc(estufa()).get(0);
        int vagasAntes = vagaBackend().getQuantidade();

        mvc.perform(post("/candidaturas/" + c.getId() + "/recusar").session(ricardo()))
                .andExpect(redirectedUrl("/projeto/1/candidaturas"));

        assertEquals(SituacaoCandidatura.RECUSADA, candidaturas.findById(c.getId()).orElseThrow().getSituacao());
        assertEquals(vagasAntes, vagaBackend().getQuantidade());
        Usuario g = usuarios.findByEmailIgnoreCase(Sessoes.GABRIEL).orElseThrow();
        assertTrue(notificacoes.findByDestinatarioOrderByCriadaEmDesc(g).get(0).getTexto().contains("não foi aprovada"));
    }

    @Test
    void regrasDaCandidatura() throws Exception {
        String vaga = vagaBackend().getId().toString();

        // mensagem curta demais
        mvc.perform(post("/projeto/1/candidatura").session(gabriel()).param("vagaId", vaga).param("mensagem", "oi"))
                .andExpect(flash().attribute("aviso", containsString("pelo menos 20")));

        // repetida
        candidatarGabriel();
        mvc.perform(post("/projeto/1/candidatura").session(gabriel()).param("vagaId", vaga).param("mensagem", MENSAGEM))
                .andExpect(flash().attribute("aviso", containsString("já se candidatou")));

        // quem está no modo "montar equipe" não se candidata
        mvc.perform(post("/projeto/3/candidatura").session(ricardo())
                        .param("vagaId", projetos.findById(3L).orElseThrow().getVagas().get(0).getId().toString())
                        .param("mensagem", MENSAGEM))
                .andExpect(flash().attribute("aviso", containsString("montar equipe")));

        // projeto em análise (o 4) não recebe candidaturas
        mvc.perform(post("/projeto/4/candidatura").session(gabriel())
                        .param("vagaId", projetos.findById(4L).orElseThrow().getVagas().get(0).getId().toString())
                        .param("mensagem", MENSAGEM))
                .andExpect(flash().attribute("aviso", containsString("não está recebendo")));

        assertEquals(1, candidaturas.count());
    }

    @Test
    void soOCoordenadorGerenciaOProjeto() throws Exception {
        mvc.perform(get("/projeto/1/editar").session(gabriel())).andExpect(status().isForbidden());
        mvc.perform(get("/projeto/1/candidaturas").session(gabriel())).andExpect(status().isForbidden());
        mvc.perform(post("/projeto/1/excluir").session(gabriel())).andExpect(status().isForbidden());

        candidatarGabriel();
        Candidatura c = candidaturas.findByProjetoOrderByEnviadaEmDesc(estufa()).get(0);
        mvc.perform(post("/candidaturas/" + c.getId() + "/aceitar").session(Sessoes.de(usuarios, Sessoes.BEATRIZ_SANTOS)))
                .andExpect(status().isForbidden());
    }

    @Test
    void coordenadorPublicaEditaEExcluiProjeto() throws Exception {
        MockHttpSession sessao = ricardo();
        long antes = projetos.count();

        mvc.perform(post("/projetos/novo").session(sessao)
                        .param("titulo", "Horta Comunitária Inteligente").param("categoria", "Extensão")
                        .param("campus", "pires-do-rio").param("resumo", "Sensores de umidade para a horta da escola.")
                        .param("descricao", "Projeto de extensão com escolas públicas de Pires do Rio.")
                        .param("sobre", "Primeiro parágrafo.\n\nSegundo parágrafo.")
                        .param("competencias", "Arduino, Python, Hidroponia")
                        .param("vagasAbertas", "true").param("_vagasAbertas", "on")
                        .param("vagas[0].titulo", "Programador do sensor").param("vagas[0].quantidade", "2")
                        .param("vagas[0].habilidades", "Arduino, C++"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("aviso", containsString("publicado")));

        assertEquals(antes + 1, projetos.count());
        Projeto novo = projetos.findByCoordenadorOrderByIdDesc(usuarios.findByEmailIgnoreCase(Sessoes.RICARDO).get()).get(0);
        assertEquals("Horta Comunitária Inteligente", novo.getTitulo());
        assertEquals(2, novo.getParagrafos().size());
        assertEquals(3, novo.getCompetencias().size());
        assertEquals(1, novo.getVagas().size());
        assertEquals(2, novo.getVagas().get(0).getQuantidade());
        assertTrue(novo.isAceitaCandidaturas());

        // editar: muda o título e troca a vaga por duas novas
        mvc.perform(post("/projeto/" + novo.getId() + "/editar").session(sessao)
                        .param("titulo", "Horta Comunitária Inteligente 2.0").param("categoria", "Extensão")
                        .param("campus", "pires-do-rio").param("resumo", "Resumo novo.")
                        .param("descricao", "Descrição nova.").param("competencias", "Arduino").param("_vagasAbertas", "on")
                        .param("vagas[0].titulo", "Designer").param("vagas[0].quantidade", "1")
                        .param("vagas[1].titulo", "Agrônomo(a)").param("vagas[1].quantidade", "1"))
                .andExpect(redirectedUrl("/projeto/" + novo.getId()));
        Projeto editado = projetos.findById(novo.getId()).orElseThrow();
        assertEquals("Horta Comunitária Inteligente 2.0", editado.getTitulo());
        assertEquals(2, editado.getVagas().size());
        assertFalse(editado.isVagasAbertas());   // checkbox desmarcado

        // formulário inválido volta com os erros
        mvc.perform(post("/projetos/novo").session(sessao).param("titulo", "").param("vagas[0].titulo", ""))
                .andExpect(view().name("projeto-form"))
                .andExpect(model().attributeHasFieldErrors("projetoForm", "titulo", "resumo", "vagas[0].titulo"));

        // excluir
        mvc.perform(post("/projeto/" + novo.getId() + "/excluir").session(sessao)).andExpect(redirectedUrl("/meus-projetos"));
        assertFalse(projetos.existsById(novo.getId()));
    }

    @Test
    void vagaComCandidaturaNaoPodeSerRemovida() throws Exception {
        candidatarGabriel();
        // o formulário de edição sem a vaga de backend (só as outras duas)
        Projeto p = estufa();
        mvc.perform(post("/projeto/1/editar").session(ricardo())
                        .param("titulo", p.getTitulo()).param("categoria", "Extensão").param("campus", "anapolis")
                        .param("resumo", "Resumo.").param("descricao", "Descrição.").param("competencias", "Java")
                        .param("vagas[0].id", p.getVagas().get(1).getId().toString()).param("vagas[0].titulo", "Sensores")
                        .param("vagas[1].id", p.getVagas().get(2).getId().toString()).param("vagas[1].titulo", "Design"))
                .andExpect(view().name("projeto-form"))
                .andExpect(content().string(containsString("já recebeu candidaturas")));
    }

    @Test
    void quemEstaNoModoParticiparNaoPublicaProjeto() throws Exception {
        mvc.perform(get("/projetos/novo").session(gabriel()))
                .andExpect(redirectedUrl("/meus-projetos"))
                .andExpect(flash().attribute("aviso", containsString("montar equipe")));
    }

    @Test
    void notificacaoMarcadaComoLida() throws Exception {
        Usuario g = usuarios.findByEmailIgnoreCase(Sessoes.GABRIEL).orElseThrow();
        long naoLidas = notificacoes.countByDestinatarioAndLidaFalse(g);
        Long id = notificacoes.findByDestinatarioOrderByCriadaEmDesc(g).stream().filter(n -> !n.isLida()).findFirst().orElseThrow().getId();

        mvc.perform(post("/notificacoes/" + id + "/lida").session(gabriel())).andExpect(status().isNoContent());
        assertEquals(naoLidas - 1, notificacoes.countByDestinatarioAndLidaFalse(g));

        mvc.perform(post("/notificacoes/lidas").session(gabriel())).andExpect(status().isNoContent());
        assertEquals(0, notificacoes.countByDestinatarioAndLidaFalse(g));
    }
}
