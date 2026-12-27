/*
 * TICO - script.js
 * Funcionalidades de interface em JavaScript puro (sem bibliotecas).
 * O mesmo arquivo é carregado em todas as páginas. Cada função primeiro
 * procura os elementos de que precisa; se a página não os tiver, ela
 * simplesmente não faz nada.
 * As telas vêm prontas do servidor (Spring + Thymeleaf). Conta, projetos,
 * candidaturas e notificações são gravados no banco pelo servidor; só as
 * publicações, apoios e comentários do feed ainda ficam no localStorage
 * do navegador (seção 14).
 *
 * SUMÁRIO
 *   Gerais (todas as páginas)        Por página
 *    1. Avisos (toast)                 7. Interações do feed
 *    2. Menu no celular                8. Nova publicação no feed
 *    3. Animação de entrada            9. Configurações
 *    4. Busca em tempo real           10. Cadastro
 *    5. Filtros de talentos/editais   11. Login (modo demonstração)
 *    6. Validação de formulários      12. Notificações (sino)
 *                                     13. Candidatura a vagas
 *   14. Persistência da demonstração  15. Currículo
 *   16. Pequenas ações (copiar link, salvar projeto, avisos)
 *                                     17. Formulário de projeto (vagas)
 */

// Executa tudo depois que o HTML terminou de carregar
document.addEventListener('DOMContentLoaded', function () {
    // gerais
    restaurarPublicacoes();     // antes da busca e do feed (seção 7)
    configurarAvisos();
    configurarMenuCelular();
    animarEntradaDosCards();
    configurarBusca();
    configurarFiltrosTalentos();
    configurarFiltrosEditais();
    configurarValidacao();      // antes das configurações: valida antes de salvar
    // por página
    configurarFeed();
    configurarPublicacao();
    configurarConfiguracoes();
    configurarCadastro();
    configurarLogin();
    configurarNotificacoes();
    configurarCandidatura();
    configurarDemonstracao();
    configurarCurriculo();
    configurarFormularioProjeto();
    configurarAcoesGerais();
});


/* ------------------------------------------------------------------
 * 1. AVISOS (toast)
 * Mostra uma mensagem pequena no canto da tela por alguns segundos.
 * Substitui o alert(), que trava a página.
 * ------------------------------------------------------------------ */
function mostrarAviso(mensagem) {
    const aviso = document.createElement('div');
    aviso.className = 'toast-aviso';
    aviso.textContent = mensagem;
    document.body.appendChild(aviso);

    // pequeno atraso para o CSS conseguir animar a entrada
    setTimeout(function () { aviso.classList.add('visivel'); }, 10);

    // some depois de 3 segundos
    setTimeout(function () {
        aviso.classList.remove('visivel');
        setTimeout(function () { aviso.remove(); }, 300);
    }, 3000);
}

// Qualquer botão com o atributo data-aviso="texto" mostra esse texto ao ser clicado
function configurarAvisos() {
    document.querySelectorAll('[data-aviso]').forEach(function (botao) {
        botao.addEventListener('click', function (evento) {
            evento.preventDefault();
            mostrarAviso(botao.dataset.aviso);
        });
    });

    // Links ainda sem destino (href="#") avisam em vez de pular para o topo
    document.querySelectorAll('a[href="#"]').forEach(function (link) {
        if (link.classList.contains('quick-pill')) return; // as pílulas têm função própria
        link.addEventListener('click', function (evento) {
            evento.preventDefault();
            mostrarAviso('Recurso disponível em breve.');
        });
    });
}


/* ------------------------------------------------------------------
 * 2. MENU NO CELULAR
 * Em telas pequenas o menu lateral fica recolhido; o botão com
 * três linhas (hambúrguer) abre e fecha. Esc também fecha.
 * ------------------------------------------------------------------ */
function configurarMenuCelular() {
    const botao = document.querySelector('.botao-menu');
    if (!botao) return;

    const barraLateral = botao.closest('.sidebar');
    const icone = botao.querySelector('i');

    function alternar(abrir) {
        barraLateral.classList.toggle('menu-aberto', abrir);
        botao.setAttribute('aria-expanded', abrir ? 'true' : 'false');
        botao.setAttribute('aria-label', abrir ? 'Fechar menu' : 'Abrir menu');
        if (icone) icone.className = abrir ? 'fa-solid fa-xmark' : 'fa-solid fa-bars';
    }

    botao.addEventListener('click', function () {
        alternar(!barraLateral.classList.contains('menu-aberto'));
    });

    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape' && barraLateral.classList.contains('menu-aberto')) {
            alternar(false);
            botao.focus();
        }
    });
}


/* ------------------------------------------------------------------
 * 3. ANIMAÇÃO DE ENTRADA
 * Os cards aparecem suavemente quando entram na área visível da tela.
 * IntersectionObserver avisa quando um elemento fica visível.
 * ------------------------------------------------------------------ */
function animarEntradaDosCards() {
    const seletores = '.post-card, .card, .talent-card-item, .project-card-item, .edital-card, .settings-card';
    const cards = document.querySelectorAll(seletores);

    // navegador muito antigo: não anima, só mostra
    if (!('IntersectionObserver' in window)) return;

    const observador = new IntersectionObserver(function (entradas) {
        entradas.forEach(function (entrada) {
            if (entrada.isIntersecting) {
                entrada.target.classList.add('revelado');
                observador.unobserve(entrada.target); // anima só uma vez
            }
        });
    }, { threshold: 0.1 });

    cards.forEach(function (card) {
        card.classList.add('revelar');
        observador.observe(card);
    });
}


/* ------------------------------------------------------------------
 * 4. BUSCA EM TEMPO REAL (feed e explorar)
 * Enquanto o usuário digita, esconde os cards que não contêm o texto.
 * Em Explorar, as pílulas de tecnologia somam um segundo filtro.
 * Quando nada sobra, aparece um aviso com o botão "Limpar busca".
 * ------------------------------------------------------------------ */
function configurarBusca() {
    // o Banco de Talentos tem filtros próprios (seção 5)
    if (document.getElementById('filtros-talentos')) return;

    const cards = Array.from(document.querySelectorAll('.post-card, .project-card-item, .talent-card-item'));
    if (cards.length === 0) return;

    const campos = document.querySelectorAll('.search-box input, .filter-search-input input');
    const pilulas = document.querySelectorAll('.quick-pill');
    const contador = document.getElementById('contador-projetos');
    let termoPilula = '';

    // Um aviso de "nada encontrado" para cada lista de cards da página
    const listas = [];
    cards.forEach(function (card) {
        const pai = card.parentElement;
        if (listas.some(function (l) { return l.pai === pai; })) return;
        const vazio = criarEstadoVazio('Nada encontrado para essa busca.', 'Limpar busca', limparTudo);
        pai.appendChild(vazio);
        listas.push({ pai: pai, vazio: vazio });
    });

    function aplicar() {
        // usa o primeiro campo de busca que tiver texto
        let termo = '';
        campos.forEach(function (c) { if (c.value.trim() !== '') termo = c.value; });

        cards.forEach(function (card) {
            const texto = normalizar(card.textContent);
            const mostrar = texto.includes(normalizar(termo)) && texto.includes(normalizar(termoPilula));
            card.hidden = !mostrar;
        });

        // cada lista mostra o aviso só quando todos os seus cards sumiram
        listas.forEach(function (l) {
            const visiveis = l.pai.querySelectorAll(':scope > :is(.post-card, .project-card-item, .talent-card-item):not([hidden])').length;
            l.vazio.hidden = visiveis > 0;
        });

        if (contador) {
            const projetos = document.querySelectorAll('.project-card-item:not([hidden])').length;
            contador.textContent = textoContador(projetos, 'projeto', 'projetos');
        }
    }

    function limparTudo() {
        campos.forEach(function (c) { c.value = ''; });
        termoPilula = '';
        pilulas.forEach(function (p, i) { p.classList.toggle('active', i === 0); });
        aplicar();
    }

    campos.forEach(function (campo) {
        // impede que Enter envie o formulário (no modo estático não há servidor)
        campo.addEventListener('keydown', function (evento) {
            if (evento.key === 'Enter') evento.preventDefault();
        });
        campo.addEventListener('input', aplicar);
    });

    // Pílulas: "Todas" limpa; nas outras usa a primeira palavra (ex: "Java / Spring" -> "Java")
    pilulas.forEach(function (pilula) {
        pilula.addEventListener('click', function (evento) {
            evento.preventDefault();
            pilulas.forEach(function (p) { p.classList.remove('active'); });
            pilula.classList.add('active');
            const texto = pilula.textContent.trim();
            termoPilula = texto === 'Todas' ? '' : texto.split('/')[0].trim();
            aplicar();
        });
    });
}

// Remove acentos e deixa tudo minúsculo: "Hidroponía" -> "hidroponia"
function normalizar(texto) {
    return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();
}

// "Exibindo 1 talento" / "Exibindo 3 talentos"
function textoContador(n, singular, plural) {
    return 'Exibindo ' + n + ' ' + (n === 1 ? singular : plural);
}

// Cria o bloco "nada encontrado" com um botão de ação (começa escondido)
function criarEstadoVazio(mensagem, textoBotao, aoClicar) {
    const bloco = document.createElement('div');
    bloco.className = 'estado-vazio';
    bloco.hidden = true;

    const icone = document.createElement('i');
    icone.className = 'fa-solid fa-magnifying-glass';
    const texto = document.createElement('p');
    texto.textContent = mensagem;
    const botao = document.createElement('button');
    botao.type = 'button';
    botao.className = 'btn-outline btn-sm';
    botao.textContent = textoBotao;
    botao.addEventListener('click', aoClicar);

    bloco.append(icone, texto, botao);
    return bloco;
}


/* ------------------------------------------------------------------
 * 5. FILTROS DO BANCO DE TALENTOS E DE EDITAIS
 * Os dados de cada card ficam em atributos data-* no HTML:
 *   data-campus="anapolis"  data-disponibilidade="imediata bolsa"
 *   data-cadastro="2026-11-18"  data-tipo="bolsas"
 * ------------------------------------------------------------------ */
function configurarFiltrosTalentos() {
    const form = document.getElementById('filtros-talentos');
    if (!form) return;

    const grade = document.querySelector('.talents-grid');
    const cards = Array.from(grade.querySelectorAll('.talent-card-item'));
    const contador = document.getElementById('contador-talentos');
    const busca = form.elements['busca'];
    const campus = form.elements['campus'];
    const disponibilidade = form.elements['disponibilidade'];
    const ordenacao = form.elements['ordenacao'];

    const vazio = criarEstadoVazio('Nenhum talento encontrado com esses filtros.', 'Limpar filtros', function () {
        form.reset();
        aplicar();
    });
    grade.after(vazio);

    function aplicar() {
        let visiveis = 0;

        cards.forEach(function (card) {
            const okTexto = normalizar(card.textContent).includes(normalizar(busca.value));
            const okCampus = campus.value === '' || card.dataset.campus === campus.value;
            const okDisponibilidade = disponibilidade.value === '' ||
                card.dataset.disponibilidade.split(' ').includes(disponibilidade.value);

            const mostrar = okTexto && okCampus && okDisponibilidade;
            card.hidden = !mostrar;
            if (mostrar) visiveis++;
        });

        ordenar();
        contador.textContent = textoContador(visiveis, 'talento', 'talentos');
        vazio.hidden = visiveis > 0;
    }

    // Reordena os cards dentro da grade conforme o select de ordenação
    function ordenar() {
        const ordem = ordenacao.value;
        const ordenados = cards.slice().sort(function (a, b) {
            if (ordem === 'nome') {
                return nomeDo(a).localeCompare(nomeDo(b), 'pt-BR');
            }
            if (ordem === 'recentes') {
                return b.dataset.cadastro.localeCompare(a.dataset.cadastro); // datas no formato AAAA-MM-DD
            }
            return matchDo(b) - matchDo(a); // padrão: maior afinidade primeiro
        });
        // appendChild move o elemento: no fim, a grade fica na nova ordem
        ordenados.forEach(function (card) { grade.appendChild(card); });
    }

    function nomeDo(card) { return card.querySelector('h4').textContent.trim(); }
    function matchDo(card) { return parseInt(card.querySelector('.talent-match-pill').textContent, 10) || 0; }

    // o botão Filtrar aplica sem recarregar a página
    form.addEventListener('submit', function (evento) {
        evento.preventDefault();
        aplicar();
    });
    busca.addEventListener('input', aplicar);
    [campus, disponibilidade, ordenacao].forEach(function (s) { s.addEventListener('change', aplicar); });

    aplicar();
}

function configurarFiltrosEditais() {
    const botoes = document.querySelectorAll('.event-filter-btn[data-tipo]');
    if (botoes.length === 0) return;

    const grade = document.querySelector('.events-grid');
    const cards = Array.from(document.querySelectorAll('.edital-card[data-tipo]'));
    const contador = document.getElementById('contador-editais');

    // Os números das pílulas passam a ser contados a partir dos cards reais
    botoes.forEach(function (botao) {
        const tipo = botao.dataset.tipo;
        const total = tipo === 'todos' ? cards.length : cards.filter(function (c) { return c.dataset.tipo === tipo; }).length;
        const numero = botao.querySelector('.badge-pill-count');
        if (numero) numero.textContent = total;
    });

    const vazio = criarEstadoVazio('Nenhuma oportunidade aberta nesta categoria no momento.', 'Ver todas', function () {
        filtrar('todos');
    });
    grade.after(vazio);

    function filtrar(tipo) {
        let visiveis = 0;
        cards.forEach(function (card) {
            const mostrar = tipo === 'todos' || card.dataset.tipo === tipo;
            card.hidden = !mostrar;
            if (mostrar) visiveis++;
        });
        botoes.forEach(function (b) { b.classList.toggle('active', b.dataset.tipo === tipo); });
        contador.textContent = textoContador(visiveis, 'oportunidade', 'oportunidades');
        vazio.hidden = visiveis > 0;
    }

    botoes.forEach(function (botao) {
        botao.addEventListener('click', function (evento) {
            evento.preventDefault();
            filtrar(botao.dataset.tipo);
            // guarda o filtro no endereço, para o link poder ser compartilhado
            history.replaceState(null, '', '?tipo=' + botao.dataset.tipo);
        });
    });

    // abre já filtrado se o endereço tiver ?tipo=...
    const tipoInicial = new URLSearchParams(window.location.search).get('tipo') || 'todos';
    filtrar(tipoInicial);
}


/* ------------------------------------------------------------------
 * 6. VALIDAÇÃO DE FORMULÁRIOS (cadastro e configurações)
 * Vale para todo <form data-validar>. As regras vêm dos atributos
 * do próprio HTML: required, type="email", minlength, type="url",
 * data-confirma="senha" e data-obrigatorio-se="novaSenha".
 * O erro aparece embaixo do campo depois que o usuário mexe nele,
 * e o botão de enviar só é liberado com tudo certo.
 * ------------------------------------------------------------------ */

// Formato de e-mail de qualquer domínio: algo@dominio.extensao
const REGEX_EMAIL = /^[^\s@]+@[^\s@]+\.[a-zA-Z]{2,}$/;

function configurarValidacao() {
    document.querySelectorAll('form[data-validar]').forEach(function (form) {
        const campos = Array.from(form.querySelectorAll('input, select, textarea')).filter(function (c) {
            if (c.type === 'hidden' || c.type === 'submit' || c.type === 'radio') return false;   // radios: quem confere é o servidor
            if (c.type === 'checkbox') return c.required; // só checkboxes obrigatórios (ex: termos)
            return true;
        });
        const botao = form.querySelector('[type="submit"]');

        campos.forEach(function (campo) {
            ['input', 'change', 'blur'].forEach(function (tipoEvento) {
                campo.addEventListener(tipoEvento, function () {
                    if (tipoEvento !== 'input' || campo.value !== '') campo.dataset.tocado = 'sim';
                    // campos que dependem deste (ex: senha atual depende da nova senha) também mostram erro
                    campos.forEach(function (outro) {
                        if (outro.dataset.obrigatorioSe === campo.name && campo.value !== '') outro.dataset.tocado = 'sim';
                    });
                    atualizar();
                });
            });
        });

        function atualizar() {
            let tudoCerto = true;
            campos.forEach(function (campo) {
                const erro = validarCampo(campo, form);
                if (erro) tudoCerto = false;
                mostrarErro(campo, campo.dataset.tocado === 'sim' ? erro : '');
            });
            if (botao) botao.disabled = !tudoCerto;
            form.dataset.invalido = tudoCerto ? 'nao' : 'sim';
            return tudoCerto;
        }

        // Ao tentar enviar, mostra todos os erros de uma vez
        form.addEventListener('submit', function (evento) {
            campos.forEach(function (c) { c.dataset.tocado = 'sim'; });
            if (!atualizar()) {
                evento.preventDefault();
                evento.stopImmediatePropagation();
                const primeiroErro = form.querySelector('[aria-invalid="true"]');
                if (primeiroErro) primeiroErro.focus();
            }
        });

        atualizar();
        // o preenchimento automático do navegador às vezes não avisa: confere de novo
        setTimeout(atualizar, 600);
    });
}

// Devolve a mensagem de erro do campo, ou '' se estiver tudo certo
function validarCampo(campo, form) {
    const valor = campo.type === 'password' ? campo.value : campo.value.trim();

    if (campo.type === 'checkbox') {
        return campo.checked ? '' : 'Aceite os termos para continuar.';
    }
    if (campo.required && valor === '') {
        return 'Preencha este campo.';
    }
    const dependeDe = campo.dataset.obrigatorioSe;
    if (dependeDe && form.elements[dependeDe].value !== '' && valor === '') {
        return 'Informe a senha atual para definir uma nova.';
    }
    if (valor === '') return ''; // campo opcional vazio está ok

    if (campo.type === 'email' && !REGEX_EMAIL.test(valor)) {
        return 'Digite um e-mail válido, como nome@exemplo.com.';
    }
    if (campo.minLength > 0 && valor.length < campo.minLength) {
        return 'Use pelo menos ' + campo.minLength + ' caracteres.';
    }
    if (campo.type === 'url') {
        try { new URL(valor); } catch (e) { return 'Digite o endereço completo, começando com https://.'; }
    }
    if (campo.dataset.confirma && valor !== form.elements[campo.dataset.confirma].value) {
        return 'As senhas não são iguais.';
    }
    return '';
}

// Escreve (ou apaga) a mensagem embaixo do campo
function mostrarErro(campo, mensagem) {
    const idErro = 'erro-' + (campo.id || campo.name);
    let span = document.getElementById(idErro);

    if (!span) {
        span = document.createElement('span');
        span.id = idErro;
        span.className = 'erro-campo';
        // campos com ícone ficam dentro de .input-group; o termo, dentro de .signup-terms
        const ancora = campo.closest('.input-group, .signup-terms') || campo;
        ancora.after(span);
        campo.setAttribute('aria-describedby', idErro);
    }

    span.textContent = mensagem;
    span.hidden = mensagem === '';
    campo.classList.toggle('campo-invalido', mensagem !== '');
    campo.setAttribute('aria-invalid', mensagem !== '' ? 'true' : 'false');
}


/* ------------------------------------------------------------------
 * 7. INTERAÇÕES DO FEED (feed.html)
 * Apoiar, comentar, compartilhar e enviar a colega.
 * ------------------------------------------------------------------ */
// Publicações criadas em visitas anteriores (seção 14). Roda antes da busca
// e do feed, para que elas também sejam encontradas e configuradas.
function restaurarPublicacoes() {
    if (new URLSearchParams(window.location.search).get('sort') === 'vagas') return; // filtro só de vagas
    const criadas = Demonstracao.ler('publicacoes', []);
    criadas.slice().reverse().forEach(function (p) { criarPost(p.texto, p.id, false); });
}

function configurarFeed() {
    document.querySelectorAll('.post-card').forEach(function (post) {
        configurarPost(post);
    });
}

// Separada em função própria para ser usada também nos posts novos
function configurarPost(post) {
    const botoes = post.querySelectorAll('.btn-post-action');
    if (botoes.length < 4) return;

    const [btnApoiar, btnComentar, btnCompartilhar, btnEnviar] = botoes;

    // se o post já vem apoiado no HTML (classe active), mostra o ícone preenchido
    if (btnApoiar.classList.contains('active')) {
        const icone = btnApoiar.querySelector('i');
        if (icone) icone.className = icone.className.replace('fa-regular', 'fa-solid');
    }

    // Apoiar: liga/desliga e atualiza o contador "N pessoas apoiaram"
    function definirApoio(apoiado) {
        if (btnApoiar.classList.contains('active') === apoiado) return;
        const contador = encontrarContadorDeApoios(post);
        btnApoiar.classList.toggle('active', apoiado);
        btnApoiar.setAttribute('aria-pressed', apoiado ? 'true' : 'false');
        const icone = btnApoiar.querySelector('i');
        if (icone) icone.className = icone.className.replace(apoiado ? 'fa-regular' : 'fa-solid', apoiado ? 'fa-solid' : 'fa-regular');

        if (contador) {
            let numero = parseInt(contador.textContent, 10) || 0;
            numero = apoiado ? numero + 1 : numero - 1;
            const texto = contador.dataset.texto || 'pessoas apoiaram';
            contador.textContent = numero + ' ' + (numero === 1 ? texto.replace('pessoas', 'pessoa').replace(/ram$/, 'u') : texto);
        }
    }

    // apoio dado (ou retirado) em visita anterior
    const idPost = post.dataset.postId;
    const apoiosGuardados = Demonstracao.ler('apoios', {});
    if (idPost && idPost in apoiosGuardados) definirApoio(apoiosGuardados[idPost]);

    btnApoiar.addEventListener('click', function () {
        const apoiado = !btnApoiar.classList.contains('active');
        definirApoio(apoiado);
        if (idPost) {
            const atuais = Demonstracao.ler('apoios', {});
            atuais[idPost] = apoiado;
            Demonstracao.gravar('apoios', atuais);
        }
        btnApoiar.classList.add('pulsar');
        setTimeout(function () { btnApoiar.classList.remove('pulsar'); }, 300);
    });

    // Comentar: leva o cursor até o campo de comentário
    const campoComentario = post.querySelector('.comment-input-row input');
    btnComentar.addEventListener('click', function () {
        if (campoComentario) campoComentario.focus();
        else mostrarAviso('Comentários disponíveis em breve.');
    });

    // Enter no campo de comentário adiciona o comentário na lista
    if (campoComentario) {
        // comentários feitos em visitas anteriores
        const guardados = Demonstracao.ler('comentarios', {});
        (guardados[post.dataset.postId] || []).forEach(function (texto) { adicionarComentario(post, texto); });

        campoComentario.addEventListener('keydown', function (evento) {
            if (evento.key !== 'Enter' || campoComentario.value.trim() === '') return;
            const texto = campoComentario.value.trim();
            adicionarComentario(post, texto);
            campoComentario.value = '';
            if (post.dataset.postId) {
                const atuais = Demonstracao.ler('comentarios', {});
                atuais[post.dataset.postId] = (atuais[post.dataset.postId] || []).concat(texto);
                Demonstracao.gravar('comentarios', atuais);
            }
        });
    }

    // Compartilhar: copia o endereço da página
    btnCompartilhar.addEventListener('click', function () {
        if (navigator.clipboard) {
            navigator.clipboard.writeText(window.location.href)
                .then(function () { mostrarAviso('Link copiado para a área de transferência!'); })
                .catch(function () { mostrarAviso('Não foi possível copiar o link.'); });
        } else {
            mostrarAviso('Seu navegador não permite copiar automaticamente.');
        }
    });

    btnEnviar.addEventListener('click', function () {
        mostrarAviso('Publicação enviada para seus colegas!');
    });
}

function encontrarContadorDeApoios(post) {
    const marcado = post.querySelector('.contador-apoios');
    if (marcado) return marcado;
    const spans = post.querySelectorAll('.reactions-cluster span');
    for (const span of spans) {
        if (span.textContent.includes('apoi')) return span;
    }
    return null;
}

// Cria o HTML de um comentário com o mesmo visual dos que já existem
function adicionarComentario(post, texto) {
    const caixa = post.querySelector('.post-comments-box');
    const item = document.createElement('div');
    item.className = 'comment-item revelar revelado';

    const foto = document.createElement('img');
    foto.src = 'https://ui-avatars.com/api/?name=Gabriel+Moura&background=D46A4F&color=fff&size=60';
    foto.alt = 'Você';

    const balao = document.createElement('div');
    balao.className = 'comment-bubble';
    const nome = document.createElement('strong');
    nome.textContent = 'Você • agora';
    const paragrafo = document.createElement('p');
    paragrafo.textContent = texto; // textContent evita que HTML digitado seja executado

    balao.append(nome, paragrafo);
    item.append(foto, balao);
    caixa.appendChild(item);
}


/* ------------------------------------------------------------------
 * 8. NOVA PUBLICAÇÃO NO FEED
 * Clicar em "No que você está trabalhando..." abre uma caixa de texto.
 * O post aparece no topo do feed (só nesta tela, não é salvo).
 * ------------------------------------------------------------------ */
function configurarPublicacao() {
    const gatilho = document.getElementById('abrir-publicacao');
    if (!gatilho) return;

    // cria o editor (escondido no começo)
    const editor = document.createElement('div');
    editor.className = 'editor-publicacao';
    editor.innerHTML =
        '<textarea rows="3" placeholder="Escreva sua publicação..."></textarea>' +
        '<div class="editor-botoes">' +
        '  <button type="button" class="btn-outline btn-sm" data-acao="cancelar">Cancelar</button>' +
        '  <button type="button" class="btn-primary btn-sm" data-acao="publicar">Publicar</button>' +
        '</div>';
    editor.hidden = true;
    gatilho.closest('.create-post-card').appendChild(editor);

    const textarea = editor.querySelector('textarea');

    gatilho.addEventListener('click', function () {
        editor.hidden = false;
        textarea.focus();
    });

    editor.querySelector('[data-acao="cancelar"]').addEventListener('click', function () {
        textarea.value = '';
        editor.hidden = true;
    });

    editor.querySelector('[data-acao="publicar"]').addEventListener('click', function () {
        const texto = textarea.value.trim();
        if (texto === '') {
            mostrarAviso('Escreva algo antes de publicar.');
            return;
        }
        // guarda a publicação no navegador (seção 14) para ela continuar no feed
        const id = 'novo-' + Date.now();
        const criadas = Demonstracao.ler('publicacoes', []);
        criadas.unshift({ id: id, texto: texto });
        Demonstracao.gravar('publicacoes', criadas);

        criarPost(texto, id, true);
        textarea.value = '';
        editor.hidden = true;
        mostrarAviso('Publicação criada!');
    });
}

// configurar = true para posts criados agora (os restaurados são configurados junto com os outros)
function criarPost(texto, id, configurar) {
    const primeiroPost = document.querySelector('.post-card');
    if (!primeiroPost) return;

    const post = document.createElement('article');
    post.className = 'post-card revelar revelado';
    if (id) post.dataset.postId = id;
    post.innerHTML =
        '<header class="post-header"><div class="post-author">' +
        '  <img src="https://ui-avatars.com/api/?name=Gabriel+Moura&background=D46A4F&color=fff&size=80" alt="Você" class="post-author-avatar">' +
        '  <div class="post-author-meta"><h4><span>Você</span></h4>' +
        '  <span class="post-time"><i class="fa-regular fa-clock"></i> Agora • UEG Pública</span></div>' +
        '</div></header>' +
        '<div class="post-body"><p></p></div>' +
        '<div class="post-stats-row"><div class="reactions-cluster"><span class="contador-apoios" data-texto="pessoas apoiaram">0 pessoas apoiaram</span></div></div>' +
        '<div class="post-actions-toolbar">' +
        '  <button type="button" class="btn-post-action" aria-pressed="false"><i class="fa-regular fa-thumbs-up"></i> Apoiar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-regular fa-comment-dots"></i> Comentar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-solid fa-share-nodes"></i> Compartilhar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-regular fa-paper-plane"></i> Enviar a Colega</button>' +
        '</div>' +
        '<div class="post-comments-box"><div class="comment-input-row">' +
        '  <img src="https://ui-avatars.com/api/?name=Gabriel+Moura&background=D46A4F&color=fff&size=80" alt="Avatar">' +
        '  <input type="text" placeholder="Escreva um comentário..." aria-label="Comentar a sua publicação">' +
        '</div></div>';

    // o texto do usuário entra por textContent, nunca como HTML
    post.querySelector('.post-body p').textContent = texto;

    primeiroPost.parentElement.insertBefore(post, primeiroPost);
    if (configurar) configurarPost(post);
}


/* ------------------------------------------------------------------
 * 9. CONFIGURAÇÕES (configuracoes.html)
 * Menu lateral com rolagem suave e item ativo; aviso ao salvar.
 * ------------------------------------------------------------------ */
function configurarConfiguracoes() {
    const itensMenu = document.querySelectorAll('.settings-nav-item');

    itensMenu.forEach(function (item) {
        item.addEventListener('click', function (evento) {
            const alvo = document.querySelector(item.getAttribute('href'));
            if (!alvo) return; // seção ainda não existe: deixa o link normal
            evento.preventDefault();
            itensMenu.forEach(function (i) { i.classList.remove('active'); });
            item.classList.add('active');
            alvo.scrollIntoView({ behavior: 'smooth', block: 'start' });
        });
    });

    // Interruptores e modo da conta: lembram que só valem depois de salvar
    document.querySelectorAll('.toggle-switch input, .escolha-objetivo-config input').forEach(function (chave) {
        chave.addEventListener('change', function () {
            mostrarAviso('Clique em "Salvar Preferências" para guardar a mudança.');
        });
    });

    // Sem servidor (action="#"), o formulário só confirma na tela
    document.querySelectorAll('form[action="#"]').forEach(function (form) {
        if (!form.closest('.settings-content-cards')) return;
        form.addEventListener('submit', function (evento) {
            evento.preventDefault();
            mostrarAviso('Configurações salvas!'); // só chega aqui se a validação (seção 6) passou
        });
    });
}


/* ------------------------------------------------------------------
 * 10. CADASTRO (cadastro.html)
 * Conta as competências marcadas. (A conferência das senhas está na seção 6.)
 * ------------------------------------------------------------------ */
function configurarCadastro() {
    const competencias = document.querySelectorAll('input[name="skills"]');
    if (competencias.length === 0) return;

    // cria o texto "N competências selecionadas" logo após a lista
    const contador = document.createElement('p');
    contador.className = 'contador-competencias';
    const lista = competencias[0].closest('.tag-selector-container');
    if (lista) lista.after(contador);

    function atualizarContador() {
        const marcadas = document.querySelectorAll('input[name="skills"]:checked').length;
        contador.textContent = marcadas + (marcadas === 1 ? ' competência selecionada' : ' competências selecionadas');
    }

    competencias.forEach(function (c) { c.addEventListener('change', atualizarContador); });
    atualizarContador();
}


/* ------------------------------------------------------------------
 * 11. LOGIN (login.html)
 * Modo demonstração: sem back-end, o botão Entrar sempre abre o feed,
 * sem conferir usuário e senha. Quando o Thymeleaf troca o action
 * para /login, o formulário volta a ser enviado normalmente.
 * ------------------------------------------------------------------ */
function configurarLogin() {
    const form = document.getElementById('form-login');
    if (!form) return;

    form.addEventListener('submit', function (evento) {
        const destino = form.getAttribute('action');
        // action terminando em .html = página estática, sem servidor
        if (destino.endsWith('.html')) {
            evento.preventDefault();
            window.location.href = destino; // não leva usuário e senha no endereço
        }
    });

    // Botão do olho: mostra ou esconde a senha
    const botaoVer = form.querySelector('.entrar-ver-senha');
    const senha = document.getElementById('passwordInput');
    if (botaoVer && senha) {
        botaoVer.addEventListener('click', function () {
            const mostrar = senha.type === 'password';
            senha.type = mostrar ? 'text' : 'password';
            botaoVer.setAttribute('aria-pressed', mostrar ? 'true' : 'false');
            botaoVer.setAttribute('aria-label', mostrar ? 'Esconder senha' : 'Mostrar senha');
            botaoVer.querySelector('i').className = mostrar ? 'fa-regular fa-eye-slash' : 'fa-regular fa-eye';
        });
    }
}


/* ------------------------------------------------------------------
 * 12. NOTIFICAÇÕES (sino do cabeçalho)
 * O painel abre e fecha pelo botão do sino, fecha com Esc ou com um
 * clique fora dele. Clicar numa notificação a marca como lida.
 * A marcação vai para o servidor com fetch (NotificacaoController), sem
 * recarregar a página: POST /notificacoes/{id}/lida e /notificacoes/lidas.
 * ------------------------------------------------------------------ */
function configurarNotificacoes() {
    const botao = document.querySelector('.botao-notificacoes');
    const painel = document.getElementById('painel-notificacoes');

    document.querySelectorAll('.item-notificacao[data-id]').forEach(function (item) {
        item.querySelector('a').addEventListener('click', function () {
            if (!item.classList.contains('lida')) {
                avisarServidor('/notificacoes/' + item.dataset.id + '/lida');
            }
            marcarComoLida(item);
        });
    });

    document.querySelectorAll('[data-marcar-todas]').forEach(function (b) {
        b.addEventListener('click', function () {
            avisarServidor('/notificacoes/lidas');
            document.querySelectorAll('.item-notificacao[data-id]').forEach(function (item) {
                marcarComoLida(item);
            });
            mostrarAviso('Todas as notificações foram marcadas como lidas.');
        });
    });

    atualizarContadorNotificacoes();
    if (!botao || !painel) return;

    function alternar(abrir) {
        painel.hidden = !abrir;
        botao.setAttribute('aria-expanded', abrir ? 'true' : 'false');
    }

    botao.addEventListener('click', function (evento) {
        evento.stopPropagation();
        alternar(painel.hidden);
    });

    // clique fora do painel fecha
    document.addEventListener('click', function (evento) {
        if (!painel.hidden && !painel.contains(evento.target)) alternar(false);
    });

    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape' && !painel.hidden) {
            alternar(false);
            botao.focus();
        }
    });
}

function marcarComoLida(item) {
    item.classList.add('lida');
    const marca = item.querySelector('.marca-nao-lida');
    if (marca) marca.remove();
    atualizarContadorNotificacoes();
}

// POST sem corpo para o servidor. "keepalive" deixa o pedido terminar
// mesmo se o clique levar para outra página logo em seguida.
function avisarServidor(endereco) {
    fetch(endereco, { method: 'POST', keepalive: true }).catch(function () {
        mostrarAviso('Sem conexão com o servidor. Tente de novo.');
    });
}

// Conta as não lidas (sem repetir: a página "Ver todas" tem a mesma lista do painel)
function atualizarContadorNotificacoes() {
    const naoLidas = new Set();
    document.querySelectorAll('.item-notificacao[data-id]:not(.lida)').forEach(function (item) {
        naoLidas.add(item.dataset.id);
    });
    const total = naoLidas.size;

    const contador = document.querySelector('.contador-notificacoes');
    if (contador) {
        contador.textContent = total;
        contador.hidden = total === 0;
    }
    const botao = document.querySelector('.botao-notificacoes');
    if (botao) botao.setAttribute('aria-label', 'Notificações: ' + total + ' não lidas');

    const titulo = document.querySelector('.lista-notificacoes-pagina h3');
    if (titulo) titulo.textContent = total + (total === 1 ? ' não lida' : ' não lidas');
}


/* ------------------------------------------------------------------
 * 13. CANDIDATURA A VAGAS
 * Os botões com data-candidatura trazem a vaga em atributos data-*.
 * A janela compara as competências exigidas com as do estudante
 * (data-habilidades-usuario) e pede uma mensagem. O envio é um POST
 * normal do formulário para o servidor (CandidaturaController), que
 * grava no banco e volta para a página com o aviso de confirmação.
 * ------------------------------------------------------------------ */
function configurarCandidatura() {
    const janela = document.getElementById('modal-candidatura');
    const botoes = document.querySelectorAll('[data-candidatura]');
    if (!janela || botoes.length === 0) return;

    const form = janela.querySelector('.candidatura-form');
    const campoVaga = form.querySelector('input[name="vagaId"]');
    const mensagem = document.getElementById('mensagem-candidatura');
    const erro = document.getElementById('erro-mensagem-candidatura');
    const habilidadesUsuario = (janela.dataset.habilidadesUsuario || '').split('|');
    let botaoAtual = null;

    botoes.forEach(function (b) {
        b.addEventListener('click', function () { abrir(b); });
    });

    function abrir(botao) {
        botaoAtual = botao;
        janela.querySelector('[data-campo="vaga"]').textContent = 'Vaga: ' + botao.dataset.vaga;
        janela.querySelector('[data-campo="projeto"]').textContent = 'Projeto: ' + botao.dataset.projeto;
        campoVaga.value = botao.dataset.vagaId;   // o servidor precisa saber qual vaga
        preencherComparacao(botao.dataset.habilidades.split('|').filter(Boolean));

        mensagem.value = '';
        erro.hidden = true;
        mensagem.removeAttribute('aria-invalid');

        janela.hidden = false;
        janela.classList.add('aberto');
        document.body.classList.add('sem-rolagem');
        mensagem.focus();
    }

    function fechar() {
        janela.classList.remove('aberto');
        janela.hidden = true;
        document.body.classList.remove('sem-rolagem');
        if (botaoAtual) botaoAtual.focus();
    }

    // Uma linha por competência exigida, com ✓ quando o estudante tem algo parecido
    function preencherComparacao(exigidas) {
        const lista = janela.querySelector('[data-campo="competencias"]');
        lista.innerHTML = '';
        let atendidas = 0;

        exigidas.forEach(function (exigida) {
            const tem = possuiCompetencia(exigida, habilidadesUsuario);
            if (tem) atendidas++;

            const item = document.createElement('li');
            item.className = tem ? 'atende' : 'falta';
            const icone = document.createElement('i');
            icone.className = tem ? 'fa-solid fa-circle-check' : 'fa-regular fa-circle';
            icone.setAttribute('aria-hidden', 'true');
            const texto = document.createElement('span');
            texto.textContent = exigida + (tem ? ' (você tem)' : ' (ainda não cadastrada)');
            item.append(icone, texto);
            lista.appendChild(item);
        });

        const porcentagem = exigidas.length === 0 ? 100 : Math.round((atendidas / exigidas.length) * 100);
        janela.querySelector('[data-campo="afinidade"]').textContent =
            'Você atende ' + atendidas + ' de ' + exigidas.length + ' competências (' + porcentagem + '% de afinidade).';
    }

    // Só segura o envio se a mensagem estiver curta; o resto quem confere é o servidor
    form.addEventListener('submit', function (evento) {
        if (mensagem.value.trim().length < 20) {
            evento.preventDefault();
            erro.hidden = false;
            mensagem.setAttribute('aria-invalid', 'true');
            mensagem.setAttribute('aria-describedby', 'erro-mensagem-candidatura');
            mensagem.focus();
            return;
        }
        const enviar = form.querySelector('[type="submit"]');
        enviar.disabled = true;   // evita duplo clique
        enviar.innerHTML = '<i class="fa-solid fa-spinner fa-spin" aria-hidden="true"></i> Enviando...';
    });

    mensagem.addEventListener('input', function () {
        if (mensagem.value.trim().length >= 20) {
            erro.hidden = true;
            mensagem.removeAttribute('aria-invalid');
        }
    });

    janela.querySelectorAll('[data-fechar-modal]').forEach(function (b) { b.addEventListener('click', fechar); });
    janela.addEventListener('click', function (evento) { if (evento.target === janela) fechar(); });
    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape' && !janela.hidden) fechar();
    });
}

// "Java" combina com "Java / Spring Boot"; "Spring Boot" combina com "Java / Spring Boot"
function possuiCompetencia(exigida, doUsuario) {
    const partesExigidas = normalizar(exigida).split(/[\/&,]| e /).map(function (p) { return p.trim(); }).filter(Boolean);
    return doUsuario.some(function (habilidade) {
        const h = normalizar(habilidade);
        return h !== '' && partesExigidas.some(function (parte) { return h.includes(parte) || parte.includes(h); });
    });
}


/* ------------------------------------------------------------------
 * 14. PERSISTÊNCIA DA DEMONSTRAÇÃO (localStorage)
 * Guarda no navegador o que ainda não vai para o servidor: publicações,
 * apoios e comentários do feed, projetos salvos e as seções escolhidas
 * no currículo. Conta, projetos, candidaturas e notificações já estão
 * no banco de dados.
 * Todas as chaves começam com "tico.demo." e o botão "Restaurar dados
 * de demonstração" (Configurações) apaga todas.
 * ------------------------------------------------------------------ */
const Demonstracao = {
    prefixo: 'tico.demo.',

    ler: function (chave, valorPadrao) {
        try {
            const texto = localStorage.getItem(this.prefixo + chave);
            return texto === null ? valorPadrao : JSON.parse(texto);
        } catch (e) {
            return valorPadrao; // navegador sem localStorage (ex: modo privado antigo)
        }
    },

    gravar: function (chave, valor) {
        try {
            localStorage.setItem(this.prefixo + chave, JSON.stringify(valor));
        } catch (e) { /* sem espaço ou bloqueado: a demonstração segue sem guardar */ }
    },

    chaves: function () {
        const lista = [];
        try {
            for (let i = 0; i < localStorage.length; i++) {
                const chave = localStorage.key(i);
                if (chave.startsWith(this.prefixo)) lista.push(chave);
            }
        } catch (e) { /* idem */ }
        return lista;
    },

    limpar: function () {
        this.chaves().forEach(function (chave) { localStorage.removeItem(chave); });
    }
};

function configurarDemonstracao() {
    const botao = document.querySelector('[data-restaurar-demonstracao]');
    const resumo = document.querySelector('[data-resumo-demonstracao]');
    if (!botao) return;

    const quantidade = Demonstracao.chaves().length;
    if (resumo) {
        resumo.textContent = quantidade === 0
            ? 'Nenhuma alteração guardada neste navegador.'
            : quantidade + (quantidade === 1 ? ' tipo de alteração guardado' : ' tipos de alteração guardados') + ' neste navegador.';
    }

    botao.addEventListener('click', function () {
        Demonstracao.limpar();
        mostrarAviso('Dados de demonstração restaurados.');
        setTimeout(function () { window.location.reload(); }, 800);
    });
}


/* ------------------------------------------------------------------
 * 15. CURRÍCULO (curriculo.html)
 * Os checkboxes mostram ou escondem as seções da folha, e o botão
 * Baixar PDF abre a impressão do navegador (o CSS @media print deixa
 * só a folha na página impressa).
 * ------------------------------------------------------------------ */
function configurarCurriculo() {
    const opcoes = document.querySelectorAll('[data-alternar-secao]');
    if (opcoes.length === 0) return;

    const escolhas = Demonstracao.ler('secoesCurriculo', {});

    opcoes.forEach(function (opcao) {
        const nome = opcao.dataset.alternarSecao;
        const secao = document.querySelector('[data-secao="' + nome + '"]');
        if (nome in escolhas) opcao.checked = escolhas[nome];

        function aplicar() {
            if (secao) secao.hidden = !opcao.checked;
        }
        opcao.addEventListener('change', function () {
            aplicar();
            const atuais = Demonstracao.ler('secoesCurriculo', {});
            atuais[nome] = opcao.checked;
            Demonstracao.gravar('secoesCurriculo', atuais);
        });
        aplicar();
    });

    const imprimir = document.querySelector('[data-imprimir]');
    if (imprimir) imprimir.addEventListener('click', function () { window.print(); });
}


/* ------------------------------------------------------------------
 * 16. PEQUENAS AÇÕES
 * Avisos que o servidor pede (data-aviso-inicial), copiar link,
 * salvar projeto e formulários que só confirmam na tela.
 * ------------------------------------------------------------------ */
function configurarAcoesGerais() {
    // Ex: depois de salvar as configurações, o servidor volta com ?salvo
    document.querySelectorAll('[data-aviso-inicial]').forEach(function (el) {
        mostrarAviso(el.dataset.avisoInicial);
    });

    document.querySelectorAll('[data-copiar-link]').forEach(function (botao) {
        botao.addEventListener('click', function () {
            if (!navigator.clipboard) {
                mostrarAviso('Seu navegador não permite copiar automaticamente.');
                return;
            }
            navigator.clipboard.writeText(window.location.href.split('#')[0])
                .then(function () { mostrarAviso('Link do projeto copiado!'); })
                .catch(function () { mostrarAviso('Não foi possível copiar o link.'); });
        });
    });

    // Salvar projeto: liga/desliga e lembra no navegador
    document.querySelectorAll('[data-salvar-projeto]').forEach(function (botao) {
        const id = botao.dataset.projetoId;
        function desenhar(salvo) {
            botao.setAttribute('aria-pressed', salvo ? 'true' : 'false');
            botao.querySelector('i').className = salvo ? 'fa-solid fa-bookmark' : 'fa-regular fa-bookmark';
            botao.querySelector('span').textContent = salvo ? 'Salvo' : 'Salvar';
        }
        desenhar(Demonstracao.ler('projetosSalvos', []).includes(id));

        botao.addEventListener('click', function () {
            let salvos = Demonstracao.ler('projetosSalvos', []);
            const salvo = !salvos.includes(id);
            salvos = salvo ? salvos.concat(id) : salvos.filter(function (s) { return s !== id; });
            Demonstracao.gravar('projetosSalvos', salvos);
            desenhar(salvo);
            mostrarAviso(salvo ? 'Projeto salvo nos seus favoritos.' : 'Projeto removido dos favoritos.');
        });
    });

    // Formulários que apagam algo pedem confirmação antes (ex: excluir projeto)
    document.querySelectorAll('form[data-confirmar]').forEach(function (form) {
        form.addEventListener('submit', function (evento) {
            if (!window.confirm(form.dataset.confirmar)) evento.preventDefault();
        });
    });

    // Formulários de janelas que ainda não gravam no servidor (ex: convite em Explorar)
    document.querySelectorAll('form[data-aviso-envio]').forEach(function (form) {
        form.addEventListener('submit', function (evento) {
            evento.preventDefault();
            mostrarAviso(form.dataset.avisoEnvio);
            form.reset();
            window.location.hash = ''; // fecha a janela feita com :target
        });
    });
}


/* ------------------------------------------------------------------
 * 17. FORMULÁRIO DE PROJETO (projeto-form.html)
 * "Adicionar vaga" copia o <template id="modelo-vaga"> e "Remover" tira a
 * linha. Antes de enviar, as linhas são renumeradas (vagas[0], vagas[1]...)
 * para o Spring montar a lista List<VagaForm> sem buracos.
 * ------------------------------------------------------------------ */
function configurarFormularioProjeto() {
    const form = document.querySelector('[data-formulario-projeto]');
    if (!form) return;
    const lista = form.querySelector('[data-lista-vagas]');
    const modelo = document.getElementById('modelo-vaga');

    // troca o número dentro de "vagas[3].titulo" pelo índice certo
    function renumerar() {
        lista.querySelectorAll('[data-vaga]').forEach(function (vaga, indice) {
            vaga.querySelectorAll('[name^="vagas["]').forEach(function (campo) {
                campo.name = campo.name.replace(/^vagas\[[^\]]*\]/, 'vagas[' + indice + ']');
                if (campo.id) campo.id = campo.name.replace(/[\[\].]/g, '');
            });
            const titulo = vaga.querySelector('[data-numero-vaga]');
            if (titulo) titulo.textContent = 'Vaga ' + (indice + 1);
        });
    }

    form.querySelector('[data-adicionar-vaga]').addEventListener('click', function () {
        const copia = modelo.content.cloneNode(true);
        lista.appendChild(copia);
        renumerar();
        const nova = lista.lastElementChild.querySelector('input[type="text"]');
        if (nova) nova.focus();
    });

    lista.addEventListener('click', function (evento) {
        const botao = evento.target.closest('[data-remover-vaga]');
        if (!botao) return;
        botao.closest('[data-vaga]').remove();
        renumerar();
        mostrarAviso('Vaga removida. Ela só sai de verdade quando você salvar.');
    });

    form.addEventListener('submit', renumerar);
}
