package br.ueg.tico;

import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes automáticos das telas. No NetBeans: botão direito no projeto > Test
 * (o Build também roda todos os testes).
 *
 * O MockMvc "finge" ser o navegador: faz a requisição, o Spring chama o
 * controller e o Thymeleaf monta o HTML. Se algum marcador th: estiver
 * errado (por exemplo, um nome de atributo que não existe na classe), o
 * teste falha e mostra qual tela quebrou.
 *
 * @Transactional: o que um teste grava no banco é desfeito no final dele.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TelasTest {

    private static final String[] TELAS = {"/feed", "/feed?sort=recentes", "/feed?sort=vagas",
            "/perfil", "/perfil/curriculo", "/explorar", "/projeto/1", "/projeto/2", "/projeto/4", "/talentos",
            "/talentos?campus=anapolis&ordenacao=nome", "/talentos/3", "/editais", "/editais?tipo=bolsas",
            "/configuracoes", "/notificacoes", "/candidaturas", "/meus-projetos"};

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepositorio usuarios;

    @Test
    void telasPublicasAbremSemLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/cadastro")).andExpect(status().isOk());
    }

    @Test
    void todasAsTelasAbremParaUmEstudante() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.GABRIEL);
        for (String rota : TELAS) {
            mvc.perform(get(rota).session(sessao)).andExpect(status().isOk());
        }
    }

    @Test
    void todasAsTelasAbremParaUmCoordenador() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.RICARDO);
        for (String rota : TELAS) {
            mvc.perform(get(rota).session(sessao)).andExpect(status().isOk());
        }
        mvc.perform(get("/projetos/novo").session(sessao)).andExpect(status().isOk());
        mvc.perform(get("/projeto/1/editar").session(sessao)).andExpect(status().isOk());
        mvc.perform(get("/projeto/1/candidaturas").session(sessao)).andExpect(status().isOk());
    }

    @Test
    void telasInternasPedemLogin() throws Exception {
        for (String rota : TELAS) {
            mvc.perform(get(rota)).andExpect(redirectedUrl("/login"));
        }
        mvc.perform(get("/")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void feedMostraDadosDoServidor() throws Exception {
        mvc.perform(get("/feed").session(Sessoes.de(usuarios, Sessoes.GABRIEL)))
                .andExpect(content().string(containsString("Gabriel de Moura")))
                .andExpect(content().string(containsString("Sistema de Telemetria e Irrigação Inteligente")));
    }

    @Test
    void estudanteVeBotaoDeCandidaturaECoordenadorVeGerenciar() throws Exception {
        mvc.perform(get("/projeto/1").session(Sessoes.de(usuarios, Sessoes.GABRIEL)))
                .andExpect(content().string(containsString("Desenvolvedor Backend (Java &amp; Spring Boot)")))
                .andExpect(content().string(containsString("data-candidatura")))
                .andExpect(content().string(not(containsString("Gerenciar candidaturas"))));

        mvc.perform(get("/projeto/1").session(Sessoes.de(usuarios, Sessoes.RICARDO)))
                .andExpect(content().string(containsString("Gerenciar candidaturas")))
                .andExpect(content().string(not(containsString("data-candidatura"))));
    }

    @Test
    void bancoDeTalentosSoMostraQuemQuerParticipar() throws Exception {
        mvc.perform(get("/talentos").session(Sessoes.de(usuarios, Sessoes.GABRIEL)))
                .andExpect(content().string(containsString("Lucas Ferreira")))
                .andExpect(content().string(not(containsString("Ricardo Albuquerque"))));
    }

    @Test
    void enderecoInexistenteDa404() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.GABRIEL);
        mvc.perform(get("/projeto/999").session(sessao)).andExpect(status().isNotFound());
        mvc.perform(get("/talentos/999").session(sessao)).andExpect(status().isNotFound());
    }

    @Test
    void enderecosAntigosContinuamFuncionando() throws Exception {
        mvc.perform(get("/feed.html")).andExpect(redirectedUrl("/feed"));
    }
}
