package br.ueg.tico;

import br.ueg.tico.configuracao.SessaoUsuario;
import br.ueg.tico.dados.CargaInicial;
import br.ueg.tico.modelo.Objetivo;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Cadastro, login, saída e configurações da conta.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacaoTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepositorio usuarios;

    @Test
    void loginComSenhaCertaEntra() throws Exception {
        mvc.perform(post("/login").param("username", Sessoes.GABRIEL).param("password", CargaInicial.SENHA_DEMONSTRACAO))
                .andExpect(redirectedUrl("/feed"))
                .andExpect(request().sessionAttribute(SessaoUsuario.CHAVE, usuarios.findByEmailIgnoreCase(Sessoes.GABRIEL).get().getId()));
    }

    @Test
    void loginComSenhaErradaVoltaComErro() throws Exception {
        mvc.perform(post("/login").param("username", Sessoes.GABRIEL).param("password", "senha-errada"))
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").param("username", "ninguem@ueg.br").param("password", "qualquer123"))
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void sairApagaASessao() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.GABRIEL);
        mvc.perform(get("/logout").session(sessao)).andExpect(redirectedUrl("/login?logout"));
        assertTrue(sessao.isInvalid());
    }

    @Test
    void cadastroValidoCriaContaEJaEntra() throws Exception {
        mvc.perform(post("/cadastro")
                        .param("nome", "Ana Teste").param("email", "Ana.Teste@aluno.ueg.br")
                        .param("campus", "pires-do-rio").param("curso", "sistemas-internet")
                        .param("objetivo", "RECRUTAR")
                        .param("senha", "segredo123").param("confirmarSenha", "segredo123")
                        .param("skills", "Python").param("skills", "Figma"))
                .andExpect(redirectedUrl("/feed?bemvindo"));

        Usuario ana = usuarios.findByEmailIgnoreCase("ana.teste@aluno.ueg.br").orElseThrow();
        assertEquals("Câmpus Pires do Rio", ana.getCampus());
        assertEquals("Sistemas para Internet", ana.getCurso());
        assertEquals(Objetivo.RECRUTAR, ana.getObjetivo());
        assertEquals(2, ana.getHabilidades().size());
        assertNotEquals("segredo123", ana.getSenhaHash());   // a senha nunca é gravada como texto
        assertTrue(ana.getSenhaHash().startsWith("$2"));      // começa como um hash BCrypt

        // e consegue entrar depois com a senha escolhida
        mvc.perform(post("/login").param("username", "ana.teste@aluno.ueg.br").param("password", "segredo123"))
                .andExpect(redirectedUrl("/feed"));
    }

    @Test
    void cadastroInvalidoVoltaParaATelaComErros() throws Exception {
        mvc.perform(post("/cadastro")
                        .param("nome", "").param("email", "isso-nao-e-email")
                        .param("senha", "123").param("confirmarSenha", "456"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("usuarioCadastro",
                        "nome", "email", "campus", "curso", "objetivo", "senha", "confirmarSenha"));
    }

    @Test
    void cadastroComEmailRepetidoNaoPassa() throws Exception {
        long antes = usuarios.count();
        mvc.perform(post("/cadastro")
                        .param("nome", "Outro Gabriel").param("email", Sessoes.GABRIEL)
                        .param("campus", "anapolis").param("curso", "agronomia").param("objetivo", "PARTICIPAR")
                        .param("senha", "segredo123").param("confirmarSenha", "segredo123"))
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("usuarioCadastro", "email"));
        assertEquals(antes, usuarios.count());
    }

    @Test
    void configuracoesSalvamNoBanco() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.GABRIEL);
        mvc.perform(post("/configuracoes/salvar").session(sessao)
                        .param("nome", "Gabriel M. Mesquita").param("cargo", "Back-end Java")
                        .param("email", Sessoes.GABRIEL).param("campus", "anapolis")
                        .param("curso", "Sistemas para Internet (3º período)")
                        .param("habilidades", "Java, Spring Boot, Docker")
                        .param("objetivo", "RECRUTAR")
                        .param("github", "https://github.com/reigenecsxist")
                        .param("notificarEditais", "true"))
                .andExpect(redirectedUrl("/configuracoes?salvo"));

        Usuario g = usuarios.findByEmailIgnoreCase(Sessoes.GABRIEL).orElseThrow();
        assertEquals("Gabriel M. Mesquita", g.getNome());
        assertEquals("Câmpus Central • Anápolis", g.getCampus());
        assertEquals("3º período", g.getPeriodo());
        assertEquals(3, g.getHabilidades().size());
        assertEquals(Objetivo.RECRUTAR, g.getObjetivo());
        assertTrue(g.getConfiguracoes().isNotificarEditais());
        assertFalse(g.getConfiguracoes().isVisivelBancoTalentos());   // interruptor desmarcado = false
    }

    @Test
    void trocarSenhaExigeASenhaAtual() throws Exception {
        MockHttpSession sessao = Sessoes.de(usuarios, Sessoes.GABRIEL);
        mvc.perform(post("/configuracoes/salvar").session(sessao)
                        .param("nome", "Gabriel de Moura").param("email", Sessoes.GABRIEL).param("objetivo", "PARTICIPAR")
                        .param("senhaAtual", "errada").param("novaSenha", "novaSenha123"))
                .andExpect(view().name("configuracoes"))
                .andExpect(model().attributeHasErrors("usuarioForm"));

        mvc.perform(post("/configuracoes/salvar").session(sessao)
                        .param("nome", "Gabriel de Moura").param("email", Sessoes.GABRIEL).param("objetivo", "PARTICIPAR")
                        .param("senhaAtual", CargaInicial.SENHA_DEMONSTRACAO).param("novaSenha", "novaSenha123"))
                .andExpect(redirectedUrl("/configuracoes?salvo"));
        mvc.perform(post("/login").param("username", Sessoes.GABRIEL).param("password", "novaSenha123"))
                .andExpect(redirectedUrl("/feed"));
    }

    /** Conta nova tem vários campos vazios (matrícula, bio, links): todas as telas precisam abrir mesmo assim. */
    @Test
    void contaRecemCriadaAbreTodasAsTelas() throws Exception {
        for (String objetivo : new String[]{"PARTICIPAR", "RECRUTAR"}) {
            String email = "nova." + objetivo.toLowerCase() + "@ueg.br";
            mvc.perform(post("/cadastro")
                            .param("nome", "Pessoa Nova").param("email", email)
                            .param("campus", "goiania").param("curso", "docente").param("objetivo", objetivo)
                            .param("senha", "segredo123").param("confirmarSenha", "segredo123"))
                    .andExpect(redirectedUrl("/feed?bemvindo"));
            MockHttpSession sessao = Sessoes.de(usuarios, email);
            for (String rota : new String[]{"/feed?bemvindo", "/perfil", "/perfil/curriculo", "/explorar", "/projeto/1",
                    "/talentos", "/talentos/2", "/editais", "/configuracoes", "/notificacoes", "/candidaturas", "/meus-projetos"}) {
                mvc.perform(get(rota).session(sessao)).andExpect(status().isOk());
            }
        }
    }
}
