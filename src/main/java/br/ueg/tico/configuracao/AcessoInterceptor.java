package br.ueg.tico.configuracao;

import br.ueg.tico.repositorio.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Porteiro das telas internas: roda ANTES de qualquer controller.
 * Sem login (ou com um login de usuário que não existe mais), manda
 * para /login. As rotas liberadas estão na ConfiguracaoWeb.
 */
@Component
public class AcessoInterceptor implements HandlerInterceptor {

    private final UsuarioRepositorio usuarios;

    public AcessoInterceptor(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession sessao = request.getSession(false);   // false: não cria sessão nova só para conferir
        Object id = sessao == null ? null : sessao.getAttribute(SessaoUsuario.CHAVE);

        if (id instanceof Long && usuarios.existsById((Long) id)) {
            return true;    // pode seguir para o controller
        }
        if (sessao != null) {
            sessao.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;       // para aqui: o controller nem é chamado
    }
}
