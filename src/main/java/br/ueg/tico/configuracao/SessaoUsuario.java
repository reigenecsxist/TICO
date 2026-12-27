package br.ueg.tico.configuracao;

import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Guarda quem está logado.
 *
 * A HttpSession é uma "gaveta" que o servidor mantém para cada navegador
 * (identificado pelo cookie JSESSIONID). No login guardamos só o id do
 * usuário nela; a cada página buscamos o usuário no banco por esse id.
 */
@Component
public class SessaoUsuario {

    public static final String CHAVE = "usuarioId";

    private final HttpSession sessao;   // o Spring entrega a sessão do pedido que está sendo atendido
    private final UsuarioRepositorio usuarios;

    public SessaoUsuario(HttpSession sessao, UsuarioRepositorio usuarios) {
        this.sessao = sessao;
        this.usuarios = usuarios;
    }

    public void entrar(Usuario usuario) {
        // troca a sessão antiga por uma nova antes de guardar o login (evita "sequestro de sessão")
        try {
            sessao.invalidate();
        } catch (IllegalStateException jaEstavaInvalida) {
            // nada a fazer
        }
        sessao.setAttribute(CHAVE, usuario.getId());
    }

    public void sair() {
        try {
            sessao.invalidate();
        } catch (IllegalStateException jaEstavaInvalida) {
            // nada a fazer
        }
    }

    /** O usuário logado, ou vazio se ninguém entrou. */
    public Optional<Usuario> talvez() {
        Object id = sessao.getAttribute(CHAVE);
        if (id == null) return Optional.empty();
        return usuarios.findById((Long) id);
    }

    /** O usuário logado. As telas internas só chegam aqui depois do AcessoInterceptor, então ele existe. */
    public Usuario atual() {
        return talvez().orElseThrow(() -> new IllegalStateException("Nenhum usuário logado"));
    }
}
