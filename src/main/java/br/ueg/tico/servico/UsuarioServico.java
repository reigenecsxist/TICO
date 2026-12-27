package br.ueg.tico.servico;

import br.ueg.tico.configuracao.SessaoUsuario;
import br.ueg.tico.dados.Catalogos;
import br.ueg.tico.formulario.CadastroForm;
import br.ueg.tico.formulario.ContaForm;
import br.ueg.tico.modelo.ConfiguracoesConta;
import br.ueg.tico.modelo.EstatisticasTalentos;
import br.ueg.tico.modelo.Metricas;
import br.ueg.tico.modelo.Objetivo;
import br.ueg.tico.modelo.Participacao;
import br.ueg.tico.modelo.Usuario;
import br.ueg.tico.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Regras sobre usuários: cadastro, login, edição da conta e Banco de Talentos.
 */
@Service
public class UsuarioServico {

    private static final java.util.regex.Pattern CURSO_COM_PERIODO = java.util.regex.Pattern.compile("^(.*?)\\s*\\((.+)\\)\\s*$");

    private final UsuarioRepositorio repositorio;
    private final SessaoUsuario sessao;
    private final PasswordEncoder codificador;

    // O Spring entrega as dependências prontas pelo construtor (injeção de dependência)
    public UsuarioServico(UsuarioRepositorio repositorio, SessaoUsuario sessao, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.sessao = sessao;
        this.codificador = codificador;
    }

    public Usuario getUsuarioLogado() {
        return sessao.atual();
    }

    /* ---------------------------------------------------------------
     * Cadastro e login
     * --------------------------------------------------------------- */

    /** Cria a conta. O e-mail não pode se repetir; a senha vira hash BCrypt. */
    @Transactional
    public Usuario cadastrar(CadastroForm form) {
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (repositorio.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Já existe uma conta com este e-mail.");
        }

        String campus = Catalogos.nomeDoCampus(form.getCampus());
        Usuario u = new Usuario(form.getNome().trim(), Catalogos.nomeDoCurso(form.getCurso()), null, campus, form.getCampus());
        u.setEmail(email);
        u.setSenhaHash(codificador.encode(form.getSenha()));
        u.setObjetivo(form.getObjetivo());
        u.setTitulo(u.getCurso() + " • " + campus);
        u.setAvatarUrl(Catalogos.avatar(u.getNome(), "D46A4F"));
        u.setDataCadastro(LocalDate.now());
        u.setDataIngresso(mesEAno(LocalDate.now()));
        u.setDisponibilidade("imediata", "Início Imediato", "avail-open");
        u.getIdiomas().add("Português (nativo)");
        for (String skill : form.getSkills()) {
            u.adicionarHabilidade(skill, Catalogos.iconeDaHabilidade(skill));
        }
        return repositorio.save(u);
    }

    /** Confere e-mail e senha. Vazio = não confere (a tela não diz qual dos dois errou). */
    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null) return Optional.empty();
        Optional<Usuario> u = repositorio.findByEmailIgnoreCase(email.trim());
        if (u.isPresent() && u.get().getSenhaHash() != null && codificador.matches(senha, u.get().getSenhaHash())) {
            return u;
        }
        return Optional.empty();
    }

    /* ---------------------------------------------------------------
     * Configurações da conta
     * --------------------------------------------------------------- */

    /** Copia os dados do usuário para o formulário da tela de Configurações. */
    public ContaForm formularioDaConta(Usuario usuario) {
        ContaForm form = new ContaForm();
        form.setNome(usuario.getNome());
        form.setCargo(usuario.getTitulo());
        form.setEmail(usuario.getEmail());
        form.setCampus(usuario.getCampusSlug());
        form.setCurso(usuario.getCursoComPeriodo());
        form.setBio(usuario.getBio());
        form.setHabilidades(Catalogos.textoDasHabilidades(usuario.getHabilidades()));
        form.setObjetivo(usuario.getObjetivo());
        form.setGithub(usuario.getGithubUrl());
        form.setLinkedin(usuario.getLinkedinUrl());
        form.setLattes(usuario.getLattesUrl());
        ConfiguracoesConta c = usuario.getConfiguracoes();
        form.setVisivelBancoTalentos(c.isVisivelBancoTalentos());
        form.setReceberConvites(c.isReceberConvites());
        form.setInteresseBolsas(c.isInteresseBolsas());
        form.setDisponivelVoluntario(c.isDisponivelVoluntario());
        form.setNotificarEditais(c.isNotificarEditais());
        form.setNotificarMatch(c.isNotificarMatch());
        form.setBoletimSemanal(c.isBoletimSemanal());
        return form;
    }

    /** Grava as alterações da tela de Configurações no usuário logado. */
    @Transactional
    public void atualizarConta(Long idUsuario, ContaForm form) {
        Usuario u = repositorio.findById(idUsuario).orElseThrow();

        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!email.equalsIgnoreCase(u.getEmail()) && repositorio.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Este e-mail já é usado por outra conta.");
        }
        boolean trocarSenha = form.getNovaSenha() != null && !form.getNovaSenha().isEmpty();
        if (trocarSenha) {
            if (form.getNovaSenha().length() < 8) {
                throw new RegraNegocioException("A nova senha deve ter pelo menos 8 caracteres.");
            }
            if (form.getSenhaAtual() == null || !codificador.matches(form.getSenhaAtual(), u.getSenhaHash())) {
                throw new RegraNegocioException("A senha atual não confere.");
            }
            u.setSenhaHash(codificador.encode(form.getNovaSenha()));
        }

        u.setNome(form.getNome().trim());
        u.setTitulo(vazioParaNulo(form.getCargo()));
        u.setEmail(email);
        if (form.getCampus() != null && Catalogos.CAMPI.containsKey(form.getCampus())) {
            u.setCampusSlug(form.getCampus());
            u.setCampus(Catalogos.nomeDoCampus(form.getCampus()));
        }
        separarCursoEPeriodo(u, form.getCurso());
        u.setBio(vazioParaNulo(form.getBio()));
        u.getHabilidades().clear();
        u.getHabilidades().addAll(Catalogos.habilidadesDoTexto(form.getHabilidades()));
        u.setObjetivo(form.getObjetivo());
        u.setGithubUrl(vazioParaNulo(form.getGithub()));
        u.setLinkedinUrl(vazioParaNulo(form.getLinkedin()));
        u.setLattesUrl(vazioParaNulo(form.getLattes()));

        ConfiguracoesConta c = u.getConfiguracoes();
        c.setVisivelBancoTalentos(form.isVisivelBancoTalentos());
        c.setReceberConvites(form.isReceberConvites());
        c.setInteresseBolsas(form.isInteresseBolsas());
        c.setDisponivelVoluntario(form.isDisponivelVoluntario());
        c.setNotificarEditais(form.isNotificarEditais());
        c.setNotificarMatch(form.isNotificarMatch());
        c.setBoletimSemanal(form.isBoletimSemanal());
        // não precisa chamar save: dentro de @Transactional o JPA grava sozinho o que mudou no objeto
    }

    /* ---------------------------------------------------------------
     * Banco de Talentos
     * --------------------------------------------------------------- */

    /**
     * Quem está no modo "participar" e deixou o perfil visível, menos o
     * próprio usuário logado, do mais afim para o menos afim.
     */
    public List<Usuario> listarTalentos() {
        Long idLogado = sessao.talvez().map(Usuario::getId).orElse(-1L);
        List<Usuario> talentos = new ArrayList<>();
        for (Usuario u : repositorio.findByObjetivo(Objetivo.PARTICIPAR)) {
            if (!u.getId().equals(idLogado) && u.getConfiguracoes().isVisivelBancoTalentos()) {
                talentos.add(u);
            }
        }
        talentos.sort(Comparator.comparingInt(Usuario::getAfinidade).reversed().thenComparing(Usuario::getNome));
        return talentos;
    }

    /** Os primeiros talentos da lista, para o widget "Conexões Recomendadas". */
    public List<Usuario> listarRecomendados(int quantidade) {
        List<Usuario> talentos = listarTalentos();
        return talentos.subList(0, Math.min(quantidade, talentos.size()));
    }

    /** Busca qualquer usuário pelo id; se não existir, o Spring mostra a página 404. */
    public Usuario buscarTalento(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Talento não encontrado"));
    }

    public EstatisticasTalentos calcularEstatisticas() {
        List<Usuario> talentos = listarTalentos();
        Set<String> campi = new HashSet<>();
        int imediatos = 0;
        int bolsistas = 0;
        for (Usuario t : talentos) {
            campi.add(t.getCampusSlug());
            String disp = t.getDisponibilidade() == null ? "" : t.getDisponibilidade();
            if (disp.contains("imediata")) imediatos++;
            if (disp.contains("bolsa")) bolsistas++;
        }
        return new EstatisticasTalentos(talentos.size(), campi.size(), imediatos, bolsistas);
    }

    public Metricas calcularMetricas() {
        int matches = 0;
        for (Usuario t : listarTalentos()) {
            if (t.getAfinidade() >= 90) matches++;
        }
        int ativos = 0;
        for (Participacao p : getUsuarioLogado().getParticipacoes()) {
            if (!p.isConcluida()) ativos++;
        }
        return new Metricas(48, matches, ativos);
    }

    /* ---------------------------------------------------------------
     * Auxiliares
     * --------------------------------------------------------------- */

    /** "Sistemas para Internet (2º período)" -> curso e período separados. */
    private void separarCursoEPeriodo(Usuario u, String texto) {
        if (texto == null || texto.isBlank()) return;
        Matcher m = CURSO_COM_PERIODO.matcher(texto.trim());
        if (m.matches()) {
            u.setCurso(m.group(1));
            u.setPeriodo(m.group(2));
        } else {
            u.setCurso(texto.trim());
            u.setPeriodo(null);
        }
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private static String mesEAno(LocalDate data) {
        String texto = data.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR")));
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
