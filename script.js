/*
 * TICO - script.js
 * Funcionalidades de interface em JavaScript puro (sem bibliotecas).
 * O mesmo arquivo é carregado em todas as páginas. Cada função primeiro
 * procura os elementos de que precisa; se a página não os tiver, ela
 * simplesmente não faz nada. Nada é salvo em servidor ou banco de dados.
 */

// Executa tudo depois que o HTML terminou de carregar
document.addEventListener('DOMContentLoaded', function () {
    configurarAvisos();
    animarEntradaDosCards();
    configurarBusca();
    configurarFiltrosRapidos();
    configurarFeed();
    configurarPublicacao();
    configurarConfiguracoes();
    configurarCadastro();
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
 * 2. ANIMAÇÃO DE ENTRADA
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
 * 3. BUSCA EM TEMPO REAL
 * Enquanto o usuário digita, esconde os cards que não contêm o texto.
 * Funciona no feed, no banco de talentos e em explorar.
 * ------------------------------------------------------------------ */
function configurarBusca() {
    const campos = document.querySelectorAll('.search-box input, .filter-search-input input');
    const cards = document.querySelectorAll('.post-card, .talent-card-item, .project-card-item');
    if (cards.length === 0) return;

    campos.forEach(function (campo) {
        // impede que Enter envie o formulário (no modo estático não há servidor)
        campo.addEventListener('keydown', function (evento) {
            if (evento.key === 'Enter') evento.preventDefault();
        });

        campo.addEventListener('input', function () {
            filtrarCards(cards, campo.value);
        });
    });
}

// Mostra só os cards cujo texto contém o termo (sem diferenciar maiúsculas e acentos)
function filtrarCards(cards, termo) {
    const procurado = normalizar(termo);
    cards.forEach(function (card) {
        const texto = normalizar(card.textContent);
        card.style.display = texto.includes(procurado) ? '' : 'none';
    });
}

// Remove acentos e deixa tudo minúsculo: "Hidroponía" -> "hidroponia"
function normalizar(texto) {
    return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();
}


/* ------------------------------------------------------------------
 * 4. PÍLULAS DE FILTRO RÁPIDO (explorar.html)
 * Clicar em "Java / Spring" mostra só os projetos com Java.
 * ------------------------------------------------------------------ */
function configurarFiltrosRapidos() {
    const pilulas = document.querySelectorAll('.quick-pill');
    const cards = document.querySelectorAll('.project-card-item, .talent-card-item');

    pilulas.forEach(function (pilula) {
        pilula.addEventListener('click', function (evento) {
            evento.preventDefault();

            pilulas.forEach(function (p) { p.classList.remove('active'); });
            pilula.classList.add('active');

            // "Todas" mostra tudo; nas outras usa a primeira palavra (ex: "Java")
            const texto = pilula.textContent.trim();
            const termo = texto === 'Todas' ? '' : texto.split('/')[0].trim();
            filtrarCards(cards, termo);
        });
    });
}


/* ------------------------------------------------------------------
 * 5. INTERAÇÕES DO FEED (feed.html)
 * Apoiar, comentar, compartilhar e enviar a colega.
 * ------------------------------------------------------------------ */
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
        if (icone) icone.className = 'fa-solid fa-thumbs-up';
    }

    // Apoiar: liga/desliga e atualiza o contador "N pessoas apoiaram"
    btnApoiar.addEventListener('click', function () {
        const contador = encontrarContadorDeApoios(post);
        const apoiado = btnApoiar.classList.toggle('active');
        const icone = btnApoiar.querySelector('i');
        if (icone) icone.className = apoiado ? 'fa-solid fa-thumbs-up' : 'fa-regular fa-thumbs-up';

        if (contador) {
            let numero = parseInt(contador.textContent, 10) || 0;
            numero = apoiado ? numero + 1 : numero - 1;
            contador.textContent = numero + (numero === 1 ? ' pessoa apoiou' : ' pessoas apoiaram');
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
        campoComentario.addEventListener('keydown', function (evento) {
            if (evento.key !== 'Enter' || campoComentario.value.trim() === '') return;
            adicionarComentario(post, campoComentario.value.trim());
            campoComentario.value = '';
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
 * 6. NOVA PUBLICAÇÃO NO FEED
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
        criarPost(texto);
        textarea.value = '';
        editor.hidden = true;
        mostrarAviso('Publicação criada!');
    });
}

function criarPost(texto) {
    const primeiroPost = document.querySelector('.post-card');
    if (!primeiroPost) return;

    const post = document.createElement('article');
    post.className = 'post-card revelar revelado';
    post.innerHTML =
        '<header class="post-header"><div class="post-author">' +
        '  <img src="https://ui-avatars.com/api/?name=Gabriel+Moura&background=D46A4F&color=fff&size=80" alt="Você" class="post-author-avatar">' +
        '  <div class="post-author-meta"><h4><span>Você</span></h4>' +
        '  <span class="post-time"><i class="fa-regular fa-clock"></i> Agora • UEG Pública</span></div>' +
        '</div></header>' +
        '<div class="post-body"><p></p></div>' +
        '<div class="post-stats-row"><div class="reactions-cluster"><span>0 pessoas apoiaram</span></div></div>' +
        '<div class="post-actions-toolbar">' +
        '  <button type="button" class="btn-post-action"><i class="fa-regular fa-thumbs-up"></i> Apoiar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-regular fa-comment-dots"></i> Comentar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-solid fa-share-nodes"></i> Compartilhar</button>' +
        '  <button type="button" class="btn-post-action"><i class="fa-regular fa-paper-plane"></i> Enviar a Colega</button>' +
        '</div>' +
        '<div class="post-comments-box"><div class="comment-input-row">' +
        '  <img src="https://ui-avatars.com/api/?name=Gabriel+Moura&background=D46A4F&color=fff&size=80" alt="Avatar">' +
        '  <input type="text" placeholder="Escreva um comentário...">' +
        '</div></div>';

    // o texto do usuário entra por textContent, nunca como HTML
    post.querySelector('.post-body p').textContent = texto;

    primeiroPost.parentElement.insertBefore(post, primeiroPost);
    configurarPost(post);
}


/* ------------------------------------------------------------------
 * 7. CONFIGURAÇÕES (configuracoes.html)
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

    // Interruptores (liga/desliga) confirmam a mudança
    document.querySelectorAll('.toggle-switch input').forEach(function (chave) {
        chave.addEventListener('change', function () {
            mostrarAviso(chave.checked ? 'Opção ativada.' : 'Opção desativada.');
        });
    });

    // Sem servidor (action="#"), o formulário só confirma na tela
    document.querySelectorAll('form[action="#"]').forEach(function (form) {
        if (!form.closest('.settings-content-cards')) return;
        form.addEventListener('submit', function (evento) {
            evento.preventDefault();
            mostrarAviso('Configurações salvas!');
        });
    });
}


/* ------------------------------------------------------------------
 * 8. CADASTRO (cadastro.html)
 * Confere se as senhas são iguais e conta as competências marcadas.
 * ------------------------------------------------------------------ */
function configurarCadastro() {
    const senha = document.getElementById('senha');
    const confirmar = document.getElementById('confirmarSenha');

    if (senha && confirmar) {
        function conferirSenhas() {
            // setCustomValidity faz o próprio navegador bloquear o envio
            if (confirmar.value !== '' && confirmar.value !== senha.value) {
                confirmar.setCustomValidity('As senhas não conferem.');
            } else {
                confirmar.setCustomValidity('');
            }
        }
        senha.addEventListener('input', conferirSenhas);
        confirmar.addEventListener('input', conferirSenhas);
    }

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
