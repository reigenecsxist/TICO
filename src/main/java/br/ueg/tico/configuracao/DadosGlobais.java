package br.ueg.tico.configuracao;

import br.ueg.tico.dados.Catalogos;
import br.ueg.tico.modelo.Notificacao;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.repositorio.ProjetoRepositorio;
import br.ueg.tico.servico.EditalServico;
import br.ueg.tico.servico.NotificacaoServico;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dados que TODAS as telas usam: o usuário logado (cabeçalho), o número de
 * editais abertos (menu lateral) e as notificações do sino.
 *
 * O @ControllerAdvice faz o Spring chamar estes métodos antes de qualquer
 * controller e colocar o resultado no Model. Assim cada controller só
 * cuida dos dados da sua própria tela. Nas telas de login e cadastro
 * ninguém está logado, e por isso os valores vêm vazios.
 */
@ControllerAdvice
public class DadosGlobais {

    private final SessaoUsuario sessao;
    private final EditalServico editalServico;
    private final NotificacaoServico notificacaoServico;
    private final ProjetoRepositorio projetos;

    public DadosGlobais(SessaoUsuario sessao, EditalServico editalServico,
                        NotificacaoServico notificacaoServico, ProjetoRepositorio projetos) {
        this.sessao = sessao;
        this.editalServico = editalServico;
        this.notificacaoServico = notificacaoServico;
        this.projetos = projetos;
    }

    @ModelAttribute("usuarioLogado")
    public Usuario usuarioLogado() {
        return sessao.talvez().orElse(null);
    }

    @ModelAttribute("totalEditaisAbertos")
    public int totalEditaisAbertos() {
        return editalServico.contarAbertos();
    }

    @ModelAttribute("notificacoes")
    public List<Notificacao> notificacoes() {
        Optional<Usuario> u = sessao.talvez();
        return u.isPresent() ? notificacaoServico.listar(u.get()) : List.of();
    }

    @ModelAttribute("notificacoesNaoLidas")
    public long notificacoesNaoLidas() {
        Optional<Usuario> u = sessao.talvez();
        return u.isPresent() ? notificacaoServico.contarNaoLidas(u.get()) : 0;
    }

    /** Mostra "Meus Projetos" no menu para quem recruta ou já coordena algum projeto. */
    @ModelAttribute("mostrarMeusProjetos")
    public boolean mostrarMeusProjetos() {
        Optional<Usuario> u = sessao.talvez();
        return u.isPresent() && (u.get().isRecrutador() || projetos.existsByCoordenador(u.get()));
    }

    /** Listas fixas para os selects dos formulários (câmpus, categorias de projeto). */
    @ModelAttribute("catalogoCampi")
    public Map<String, String> catalogoCampi() {
        return Catalogos.CAMPI;
    }

    @ModelAttribute("catalogoCategorias")
    public Map<String, String> catalogoCategorias() {
        return Catalogos.CATEGORIAS;
    }
}
