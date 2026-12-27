package br.ueg.tico;

import br.ueg.tico.configuracao.SessaoUsuario;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.springframework.mock.web.MockHttpSession;

/**
 * Cria sessões "já logadas" para os testes, sem precisar passar pela tela de login.
 */
final class Sessoes {

    static final String GABRIEL = "gabriel.moura@ueg.br";            // estudante, modo "participar"
    static final String RICARDO = "ricardo.albuquerque@ueg.br";      // coordena o projeto 1, modo "montar equipe"
    static final String BEATRIZ_SANTOS = "beatriz.santos@aluno.ueg.br"; // estudante

    private Sessoes() {
    }

    static MockHttpSession de(UsuarioRepositorio usuarios, String email) {
        MockHttpSession sessao = new MockHttpSession();
        sessao.setAttribute(SessaoUsuario.CHAVE, usuarios.findByEmailIgnoreCase(email).orElseThrow().getId());
        return sessao;
    }
}
