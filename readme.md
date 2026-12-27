# 🐦 TICO

**TICO** é um módulo de inovação social e conexão acadêmica do ecossistema **GAIO** (Universidade Estadual de Goiás - UEG). Funciona como uma rede profissional interna (inspirada no LinkedIn) focada em conectar talentos, agrupar equipes multidisciplinares e alocar estudantes e pesquisadores de acordo com as demandas de projetos de extensão, pesquisa (PIBIC/PIBITI) e inovação tecnológica.

---

## 🎯 Objetivo do Projeto
O principal objetivo do **TICO** é facilitar a formação de equipes colaborativas entre os diversos câmpus da UEG:
- **Estudantes:** cadastram seus perfis, histórico acadêmico e competências técnicas (ex: Java, IoT, Manejo de Solo, Soldagem MIG, Design UI/UX).
- **Líderes e Orientadores:** publicam iniciativas, definem o escopo de atuação e abrem vagas vinculadas a editais de fomento ou voluntariado.
- **Modo da conta:** no cadastro a pessoa escolhe, como no LinkedIn, se quer **participar de projetos** ou **montar a equipe do seu projeto**. Dá para trocar depois em Configurações. O TICO funciona sozinho e pode ser integrado ao GAIO depois.
- **Matching:** o sistema cruza as competências exigidas pelo projeto com as habilidades dos alunos cadastrados, sugerindo conexões com afinidade técnica percentual.

---

## ⚙️ Como executar

Requisitos: **Java 17** ou mais novo e o **Apache NetBeans** (o Maven já vem nele).

1. No NetBeans: **File > Open Project** e escolha a pasta `TICO` (ela tem o `pom.xml`).
2. Clique em **Run** (F6). Na primeira vez o Maven baixa o Spring Boot (precisa de internet e demora alguns minutos).
3. Quando aparecer `Started TicoApplication` na janela Output, abra **http://localhost:8080** no navegador.
4. Para parar, clique no quadrado vermelho da janela Output.

Pelo terminal também funciona: `mvn spring-boot:run`.

**Contas de demonstração** (criadas na primeira execução, todas com a senha `tico1234`):

| E-mail | Quem é |
| :--- | :--- |
| `gabriel.moura@ueg.br` | estudante no modo "participar" (e coordenador do Módulo TICO) |
| `ricardo.albuquerque@ueg.br` | professor no modo "montar equipe", coordena a Estufa IoT (`/projeto/1`) |
| `beatriz.santos@aluno.ueg.br` | estudante de Sistemas para Internet |

**Banco de dados:** H2 gravado em `dados/tico.mv.db` (a pasta é criada sozinha e não vai para o Git). Para voltar aos dados de exemplo, pare o servidor e apague a pasta `dados`. Para ver as tabelas: **http://localhost:8080/h2-console** (JDBC URL `jdbc:h2:file:./dados/tico`, usuário `sa`, senha vazia).

**Testes automáticos:** o **Build** do NetBeans roda os 26 testes (ou botão direito no projeto > **Test**). Eles usam um banco H2 só na memória: `TelasTest` abre todas as telas, `AutenticacaoTest` cobre cadastro, login e configurações, e `FluxoMvpTest` faz o ciclo inteiro de candidatura.

**Publicar na internet:** o `Dockerfile` e o perfil `prod` (`application-prod.properties`) preparam o sistema para o Render ou o Railway com PostgreSQL. Variáveis: `SPRING_PROFILES_ACTIVE=prod`, `DATABASE_URL` (formato `jdbc:postgresql://servidor:5432/banco`), `DATABASE_USERNAME` e `DATABASE_PASSWORD`.

---

## 🗺️ Rotas

| Endereço | Tela (template) | Controller |
| :--- | :--- | :--- |
| `/` | `/feed` se entrou, senão `/login` | `AutenticacaoController` |
| `/login`, `/logout`, `/cadastro` (GET e POST) | `login.html`, `cadastro.html` | `AutenticacaoController` |
| `/feed` (`?sort=relevancia`, `recentes` ou `vagas`) | `feed.html` | `FeedController` |
| `/perfil` | `perfil.html` | `PerfilController` |
| `/perfil/curriculo` | `curriculo.html` | `PerfilController` |
| `/explorar` | `explorar.html` | `ExplorarController` |
| `/projeto/{id}` | `projeto-detalhes.html` | `ProjetoController` |
| `/meus-projetos` | `meus-projetos.html` | `ProjetoController` |
| `/projetos/novo`, `/projeto/{id}/editar` (GET e POST), `/projeto/{id}/excluir` (POST) | `projeto-form.html` | `ProjetoController` |
| `/projeto/{id}/candidatura` (POST) | volta para o projeto | `CandidaturaController` |
| `/candidaturas` | `minhas-candidaturas.html` | `CandidaturaController` |
| `/projeto/{id}/candidaturas` | `candidaturas-projeto.html` | `CandidaturaController` |
| `/candidaturas/{id}/aceitar` e `/recusar` (POST) | volta para o painel | `CandidaturaController` |
| `/talentos` e `/talentos/{id}` | `talentos.html` e `perfil-talento.html` | `TalentoController` |
| `/editais` (`?tipo=bolsas`...) | `editais-eventos.html` | `EditalController` |
| `/configuracoes` e `/configuracoes/salvar` (POST) | `configuracoes.html` | `ConfiguracoesController` |
| `/notificacoes`; `/notificacoes/{id}/lida` e `/notificacoes/lidas` (POST, via `fetch`) | `notificacoes.html` | `NotificacaoController` |
| sem permissão (projeto de outra pessoa) | `error/403.html` | o próprio Spring |
| endereço que não existe | `error/404.html` | o próprio Spring |

Só `/login`, `/cadastro`, `/logout`, o CSS e o JavaScript abrem sem login. O resto passa pelo `AcessoInterceptor`, que manda para `/login` quem não entrou.

Os endereços antigos (`feed.html`, `perfil.html`...) redirecionam para as rotas novas (`EnderecosAntigosController`).

---

## 🏗️ Arquitetura (MVC com Spring Boot)

```
navegador ──► AcessoInterceptor ──► Controller ──► Serviço ──► Repositório (Spring Data JPA) ──► banco H2
                                        │
                                        └──► Model ──► Thymeleaf monta o HTML (templates/*.html)
```

| Pacote (`src/main/java/br/ueg/tico`) | O que tem |
| :--- | :--- |
| `controle` | Um controller por tela. Recebe a requisição, pede os dados ao serviço e escolhe o template. |
| `servico` | Regras do negócio: cadastro e login (`UsuarioServico`), publicar e editar projetos (`ProjetoServico`), o ciclo da candidatura (`CandidaturaServico`), notificações, editais, feed e o cálculo de `Afinidade`. Erros que o usuário precisa ver saem como `RegraNegocioException`. |
| `repositorio` | Interfaces `JpaRepository` (`UsuarioRepositorio`, `ProjetoRepositorio`, `CandidaturaRepositorio`, `NotificacaoRepositorio`): o Spring Data cria as consultas pelo nome do método. Editais, posts e avisos ainda são listas em memória. |
| `modelo` | Entidades JPA (`Usuario`, `Projeto`, `Vaga`, `Candidatura`, `Notificacao`), partes embutidas (`Habilidade`, `Participacao`, `MembroEquipe`, `ConfiguracoesConta`), enums (`Objetivo`, `SituacaoCandidatura`) e as classes do feed e dos editais. |
| `dados` | `DadosExemplo` (dados da demonstração), `CargaInicial` (grava os exemplos no banco vazio) e `Catalogos` (câmpus, cursos, categorias e ícones das habilidades). |
| `formulario` | Objetos que recebem os formulários, com as regras de validação: `CadastroForm`, `ContaForm`, `ProjetoForm`, `VagaForm`. |
| `configuracao` | `SessaoUsuario` (quem está logado), `AcessoInterceptor` (porteiro das telas), `ConfiguracaoWeb` (registra o porteiro e o BCrypt) e `DadosGlobais` (dados que todas as telas usam). |

### Pastas de recursos (`src/main/resources`)

| Pasta | Conteúdo |
| :--- | :--- |
| `templates/` | As telas em HTML com marcadores Thymeleaf. |
| `templates/fragmentos/layout.html` | Pedaços comuns: `<head>`, menu lateral, cabeçalho com o sino, janela de candidatura e o script. Cada tela os chama com `th:replace`. |
| `templates/error/404.html` e `403.html` | Páginas de endereço não encontrado e de acesso não permitido, mostradas automaticamente pelo Spring. |
| `static/` | `style.css` e `script.js`, servidos em `/style.css` e `/script.js`. |
| `application.properties` | Porta, cache do Thymeleaf desligado, banco H2 em arquivo, `ddl-auto=update` e console do H2. |
| `application-prod.properties` | Perfil de produção: PostgreSQL com credenciais vindas de variáveis de ambiente. |

---

## 🖥️ Telas

| Tela | Descrição |
| :--- | :--- |
| **Feed** | Resumo do perfil, publicações (com vagas, fotos e anexos), ordenação por relevância/recentes/vagas e widgets de editais, conexões recomendadas e projetos em alta. |
| **Explorar** | Catálogo de projetos com vagas e de talentos, com busca e filtros por tecnologia. |
| **Detalhes do Projeto** | Descrição, competências, vagas, equipe e link de divulgação. O estudante se candidata por uma janela que compara as competências da vaga com as dele; o coordenador vê uma barra com Gerenciar candidaturas e Editar projeto. |
| **Publicar / Editar Projeto** | Formulário com dados gerais, competências e quantas vagas quiser (adicionar e remover na hora). Excluir pede confirmação. |
| **Meus Projetos** | Projetos que a pessoa coordena, com candidaturas aguardando resposta, total e tamanho da equipe. |
| **Candidaturas do Projeto** | Painel do coordenador: candidato, afinidade, competências, mensagem e os botões Aceitar e Recusar. |
| **Minhas Candidaturas** | Vagas em que o estudante se candidatou e a resposta de cada uma. |
| **Banco de Talentos** | Estatísticas e filtros por câmpus, disponibilidade e ordenação. "Ver Perfil" abre o perfil público do talento. |
| **Perfil público do talento** | Curso, câmpus, afinidade, competências, projetos e disponibilidade de outro estudante, com o botão Convidar. |
| **Editais & Eventos** | Bolsas, extensão, hackathons e mostras, com prazos calculados (o aviso vermelho só aparece quando falta uma semana ou menos). |
| **Meu Perfil** | Dados do estudante, habilidades, linha do tempo de projetos, avisos e o botão **Gerar currículo**. |
| **Currículo** | Pré-visualização em formato A4, escolha das seções e **Baixar PDF** (impressão do navegador, com estilos `@media print`). |
| **Configurações** | Dados acadêmicos, habilidades, modo da conta, preferências de match e notificações e troca de senha, tudo gravado no banco. |
| **Notificações** | Lista completa do sino do cabeçalho (cada usuário vê as suas). |
| **Login e Cadastro** | Login com e-mail e senha (hash BCrypt) e criação de conta com o modo escolhido e as competências iniciais. |

---

## ⚡ JavaScript (`static/script.js`)

Um arquivo só, em JavaScript puro, com sumário numerado. Cada função só age se a página tiver os elementos dela.

* **1–6 (todas as telas):** avisos (toast), menu no celular, animação de entrada, busca em tempo real, filtros de talentos e editais, validação de formulários.
* **7–11 (por tela):** interações do feed, nova publicação, configurações, cadastro e login.
* **12. Notificações:** o sino abre um painel, que fecha com Esc ou com um clique fora. Clicar marca como lida no servidor (`fetch` POST).
* **13. Candidatura:** janela única, preenchida com os dados da vaga (`data-*`), com a comparação de competências; o envio é um POST normal para o servidor.
* **14. Persistência da demonstração:** só o que ainda não vai para o servidor (publicações, apoios e comentários do feed, projetos salvos, seções do currículo) fica no `localStorage` (chaves `tico.demo.*`).
* **15. Currículo:** mostra e esconde as seções e abre a impressão.
* **16. Pequenas ações:** copiar link, salvar projeto, confirmação antes de excluir e avisos enviados pelo servidor.
* **17. Formulário de projeto:** adiciona e remove vagas e renumera os campos (`vagas[0].titulo`...) antes do envio.

---

## ♿ Acessibilidade

* Link **Pular para o conteúdo** no começo de cada tela (aparece ao apertar Tab).
* Botões só com ícone têm `aria-label` ("Terminar sessão", "Mais opções da publicação"...); os ícones decorativos têm `aria-hidden`.
* Campos de busca e selects com rótulo para leitores de tela; menu com `aria-current` na tela atual.
* Contorno de foco visível em links, botões e campos, dentro da paleta.
* Janela de candidatura com `role="dialog"`, foco no campo de mensagem e Esc para fechar.

---

## 🗂️ Organização do código

* **`style.css`** começa com um sumário de seções numeradas. A seção 21 tem o sino, a candidatura, o perfil público e o currículo; a seção 22, as telas do MVP (modo da conta, projetos e candidaturas).
* **Sem `style=""` nos HTML:** os estilos que estavam nas tags viraram classes utilitárias com prefixo `u-` (seção 20).
* **`docs/roteiro-demonstracao.md`:** roteiro da apresentação e lista de verificação de cada tela.
* **`docs/documentacao-tecnica.pdf`** (e `.md`): documentação técnica completa do sistema, com requisitos, arquitetura, modelo de dados, rotas, segurança, testes e roadmap.
* **`docs/tarefas-mvp.md`:** o que do GAIO foi feito no MVP e as tarefas novas, com o texto pronto para lançar.

---

## 🎨 Identidade Visual ("Argila & Tinta")

Inspirada no pássaro **Tico-tico** e nas cores de Goiás:

* **Cor Primária:** Tijolo Queimado (`#D46A4F`), em botões de ação e destaques.
* **Cor de Destaque:** Azul-Petróleo Noturno (`#182229`), no menu, nos títulos e nos cards escuros.
* **Fundo:** Algodão (`#F6F5F2`). **Superfícies:** branco com bordas `#E2DFD8`.
* **Tipografia:** [Bricolage Grotesque](https://fonts.google.com/specimen/Bricolage+Grotesque) nos títulos e [Figtree](https://fonts.google.com/specimen/Figtree) no texto.

---

## 🛠️ Tecnologias

* **Back-end:** Java 17, Spring Boot 3.3 (Spring MVC), Thymeleaf, Spring Data JPA (Hibernate), H2 / PostgreSQL, Bean Validation, BCrypt (`spring-security-crypto`), Maven.
* **Testes:** JUnit 5 e MockMvc.
* **Front-end:** HTML5 semântico, CSS3 puro, JavaScript puro.
* **Próximos passos:** publicar (Render/Railway), Spring Security com CSRF, feed no servidor, foto de perfil e currículo em PDF no servidor (`docs/tarefas-mvp.md`).

---

## 👥 Equipe e Atribuições

* **Gabriel de Moura Mesquita** (Sistemas para Internet, UEG Pires do Rio): requisitos, arquitetura Spring, back-end, telas em HTML5/Thymeleaf e CSS3.

---
*Projeto acadêmico de extensão da Universidade Estadual de Goiás (UEG). Funciona de forma independente e pode ser integrado ao GAIO no futuro.*
