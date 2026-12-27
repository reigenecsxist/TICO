# TICO: documentação técnica do sistema

26 de dez. de 2026 · @Gabriel

O TICO é uma aplicação web em Java (Spring Boot) que conecta estudantes e projetos de extensão, pesquisa e inovação da UEG. Este documento descreve a versão 0.2, o primeiro MVP: o ciclo completo de publicar um projeto, receber candidaturas e montar a equipe, com dados persistidos em banco.

## Controle do documento

| Campo | Valor |
| --- | --- |
| Produto | TICO (Talentos, Integração, Colaboração e Oportunidades) |
| Versão do sistema | 0.2.0 (MVP) |
| Instituição | Universidade Estadual de Goiás (UEG), Câmpus Pires do Rio |
| Curso | Sistemas para Internet, 2º período |
| Responsável técnico | Gabriel de Moura Mesquita |
| Repositório | GitHub, repositório TICO (branch main) |
| Gestão de tarefas | GAIO, projeto TICO (id 53) |
| Situação do documento | Versão para avaliação |

## 1. Visão geral

### 1.1 Problema

Na UEG, a formação de equipes para projetos depende de contatos pessoais e grupos de mensagens. Estudantes de outros câmpus e cursos ficam de fora, e quem coordena não tem como encontrar pessoas pelas competências.

### 1.2 Proposta

O TICO funciona como uma rede profissional interna, inspirada no LinkedIn. Cada pessoa tem um perfil com competências; projetos publicam vagas com as competências exigidas; o sistema calcula a afinidade entre os dois lados.

No cadastro, a pessoa escolhe um de dois modos, que pode trocar depois:

- **Participar de projetos**: aparece no Banco de Talentos e se candidata a vagas.
- **Montar a equipe do meu projeto**: publica projetos com vagas e escolhe quem entra.

O sistema funciona de forma independente. A integração com o GAIO (ecossistema de gestão da UEG) é uma etapa futura.

### 1.3 Escopo do MVP (versão 0.2)

O MVP entrega o ciclo principal de ponta a ponta, com usuários reais e dados persistidos:

1. A pessoa se cadastra e entra com e-mail e senha.
2. Quem está no modo recrutar publica um projeto com vagas.
3. O estudante encontra o projeto e se candidata a uma vaga.
4. O coordenador recebe a notificação, analisa e aceita ou recusa.
5. O estudante recebe a resposta; se aceito, entra na equipe e o projeto aparece no perfil dele.

### 1.4 Fora do escopo desta versão

- Feed social persistido no servidor (publicações, apoios e comentários ainda ficam no navegador).
- Editais e eventos editáveis (são dados de exemplo em memória).
- Upload de foto de perfil, currículo em PDF gerado no servidor, convite direto a talentos e recuperação de senha. As telas que já funcionam não mostram botões dessas funções; elas só aparecem como conteúdo de demonstração no feed e em editais, que ainda não têm back-end.
- API REST em JSON e integração com o GAIO.
- Publicação na internet (o projeto já está preparado, falta a conta no serviço de hospedagem).

### 1.5 Glossário

| Termo | Significado |
| --- | --- |
| Talento | Usuário no modo participar, visível no Banco de Talentos |
| Coordenador | Usuário que publicou o projeto; o único que o edita e responde às candidaturas |
| Vaga | Uma função dentro do projeto, com quantidade e competências exigidas |
| Candidatura | Pedido de um estudante para uma vaga: enviada, aceita ou recusada |
| Afinidade | Porcentagem das competências da vaga que o estudante possui |
| Modo da conta | Objetivo escolhido no cadastro: participar ou recrutar |
| MVP | Produto mínimo viável: o menor sistema em que o ciclo principal funciona |

## 2. Requisitos

### 2.1 Requisitos funcionais

| Código | Requisito | Situação na v0.2 |
| --- | --- | --- |
| RF01 | Cadastrar conta com nome, e-mail, câmpus, curso, senha, competências e modo da conta | Implementado |
| RF02 | Entrar com e-mail e senha e sair do sistema | Implementado |
| RF03 | Editar perfil, competências, links, preferências e modo da conta | Implementado |
| RF04 | Trocar a senha informando a senha atual | Implementado |
| RF05 | Publicar projeto com dados gerais, competências e vagas | Implementado |
| RF06 | Editar e excluir o próprio projeto e suas vagas | Implementado |
| RF07 | Listar e buscar projetos (Explorar) e ver os detalhes de cada um | Implementado |
| RF08 | Candidatar-se a uma vaga com mensagem ao coordenador | Implementado |
| RF09 | Acompanhar as próprias candidaturas e suas respostas | Implementado |
| RF10 | Ver as candidaturas de um projeto e aceitar ou recusar cada uma | Implementado |
| RF11 | Receber notificações de candidaturas e respostas e marcá-las como lidas | Implementado |
| RF12 | Consultar o Banco de Talentos com filtros e o perfil público de cada pessoa | Implementado |
| RF13 | Consultar editais e eventos com prazo calculado | Implementado (dados de exemplo) |
| RF14 | Gerar currículo a partir do perfil (impressão em PDF pelo navegador) | Implementado |
| RF15 | Publicar, apoiar e comentar no feed | Parcial (guardado no navegador) |

### 2.2 Requisitos não funcionais

| Código | Requisito | Como é atendido |
| --- | --- | --- |
| RNF01 | Senhas nunca armazenadas em texto | Hash BCrypt (`spring-security-crypto`) |
| RNF02 | Telas internas só com login | `AcessoInterceptor` em todas as rotas, exceto as públicas |
| RNF03 | Dados preservados entre reinicializações | Banco H2 gravado em arquivo; PostgreSQL em produção |
| RNF04 | Validação no servidor, independente do navegador | Bean Validation (`@Valid`) nos formulários |
| RNF05 | Interface responsiva | CSS com media queries; menu recolhível até 768 px |
| RNF06 | Acessibilidade | Link “pular para o conteúdo”, `aria-*`, foco visível, navegação por teclado |
| RNF07 | Credenciais de banco fora do código | Variáveis de ambiente no perfil `prod` |
| RNF08 | Regressões detectadas automaticamente | 26 testes automatizados executados em todo build |
| RNF09 | Portabilidade | Java 17, Maven e Docker; roda no NetBeans, no terminal ou em container |

### 2.3 Regras de negócio

| Código | Regra | Onde fica no código |
| --- | --- | --- |
| RN01 | O e-mail é único por conta | `UsuarioServico.cadastrar` e `atualizarConta` |
| RN02 | Senha com no mínimo 8 caracteres; confirmação igual à senha | `CadastroForm`, `AutenticacaoController` |
| RN03 | Só quem está no modo recrutar publica projetos | `ProjetoServico.publicar` |
| RN04 | Só o coordenador edita, exclui e responde candidaturas do projeto (senão, erro 403) | `ProjetoServico.buscarParaGerenciar`, `CandidaturaServico.responder` |
| RN05 | Quem está no modo recrutar não se candidata | `CandidaturaServico.candidatar` |
| RN06 | Ninguém se candidata ao próprio projeto | `CandidaturaServico.candidatar` |
| RN07 | Uma candidatura por estudante e vaga | `CandidaturaServico.candidatar` |
| RN08 | Projeto pausado, sem vagas abertas ou vaga com quantidade 0 não recebe candidaturas | `Projeto.isAceitaCandidaturas` |
| RN09 | Mensagem da candidatura com 20 a 1000 caracteres | `CandidaturaServico.candidatar` |
| RN10 | Cada candidatura é respondida uma única vez | `Candidatura.isPendente` |
| RN11 | Aceitar ocupa uma vaga, inclui o estudante na equipe e no perfil dele e o notifica | `CandidaturaServico.responder` |
| RN12 | Vaga que já recebeu candidaturas não pode ser removida (a quantidade pode ir a 0) | `ProjetoServico.atualizar` |
| RN13 | Excluir um projeto apaga suas vagas, candidaturas e as participações que apontam para ele | `ProjetoServico.excluir` |
| RN14 | O Banco de Talentos mostra só quem está no modo participar e deixou o perfil visível | `UsuarioServico.listarTalentos` |

## 3. Atores e casos de uso

O sistema tem dois papéis de uso e um visitante. Uma mesma conta pode alternar entre os papéis trocando o modo em Configurações, e quem coordena um projeto continua podendo gerenciá-lo em qualquer modo.

| Ator | Quem é | O que faz |
| --- | --- | --- |
| Visitante | Pessoa sem login | Cria conta e entra |
| Estudante (modo participar) | Aluno da UEG, de qualquer curso e câmpus | Mantém o perfil, explora projetos, candidata-se, acompanha respostas |
| Coordenador (modo recrutar) | Docente ou estudante que lidera um projeto (TCC, extensão, inovação) | Publica e edita projetos, avalia candidaturas, monta a equipe |

### 3.1 Casos de uso

| Caso de uso | Ator | Resultado |
| --- | --- | --- |
| UC01 Criar conta | Visitante | Conta criada e sessão iniciada |
| UC02 Entrar e sair | Visitante / qualquer usuário | Sessão iniciada ou encerrada |
| UC03 Manter perfil e configurações | Qualquer usuário | Dados e preferências gravados |
| UC04 Publicar projeto | Coordenador | Projeto visível em Explorar |
| UC05 Editar ou excluir projeto | Coordenador | Projeto atualizado ou removido |
| UC06 Candidatar-se a uma vaga | Estudante | Candidatura enviada; coordenador notificado |
| UC07 Acompanhar candidaturas | Estudante | Lista com a situação de cada candidatura |
| UC08 Avaliar candidaturas | Coordenador | Candidatura aceita ou recusada; estudante notificado |
| UC09 Consultar talentos e perfis | Qualquer usuário | Perfil público consultado |
| UC10 Ler notificações | Qualquer usuário | Notificações marcadas como lidas |

### 3.2 Fluxo principal do MVP

> Diagrama: **A candidatura aceita coloca o estudante na equipe** (ciclo da candidatura · 2 papéis, 1 decisão). Veja a imagem em [documentacao-tecnica.pdf](documentacao-tecnica.pdf).

Estudante (modo participar)\
Coordenador (modo recrutar)\
Publica o projeto com vagas\
Cria a conta e entra\
Encontra o projeto e se candidata · afinidade calculada no servidor\
Recebe a notificação e analisa · painel de candidaturas do projeto\
Aceita?\
Entra na equipe e no perfil · vaga ocupada e aviso no sino\
Recebe o aviso de não aprovada · pode se candidatar a outras vagas\
notificação\
sim\
não

Cada passo gera uma notificação para o outro lado; a decisão do coordenador atualiza vaga, equipe e perfil numa única transação.

## 4. Arquitetura

O TICO é um monólito Spring Boot no padrão MVC, com renderização no servidor: o Spring monta cada página com o Thymeleaf e envia o HTML pronto ao navegador. O JavaScript cuida só da interação na tela e de duas chamadas `fetch` (marcar notificações como lidas).

### 4.1 Pilha tecnológica

| Camada | Tecnologia | Versão |
| --- | --- | --- |
| Linguagem | Java | 17 |
| Framework | Spring Boot (Spring MVC, Spring Data JPA) | 3.3.5 |
| Persistência | Hibernate (JPA) | 6.5 |
| Banco de dados | H2 em arquivo (desenvolvimento) e PostgreSQL (produção) | 2.2 / 42.7 (driver) |
| Templates | Thymeleaf | 3.1 |
| Validação | Bean Validation (Hibernate Validator) | 8.0 |
| Senhas | BCrypt (`spring-security-crypto`) | 6.3 |
| Front-end | HTML5, CSS3 e JavaScript puros, Font Awesome | — |
| Build e testes | Maven, JUnit 5, MockMvc | — |
| Ambiente | Apache NetBeans, GitHub Desktop, Docker (implantação) | — |

### 4.2 Camadas

Cada camada só conversa com a de baixo. Isso permite trocar uma parte sem mexer nas outras: na migração para o banco, por exemplo, só os repositórios mudaram.

> Diagrama: **Cada camada só conversa com a de baixo** (camadas do TICO · do navegador ao banco). Veja a imagem em [documentacao-tecnica.pdf](documentacao-tecnica.pdf).

Navegador · HTML, CSS e JavaScript (script.js)\
AcessoInterceptor · confere a sessão antes de cada rota\
Controllers (controle) · recebem o pedido e escolhem a tela\
Serviços (servico) · regras de negócio e @Transactional\
Repositórios (repositorio) · interfaces Spring Data JPA\
Banco de dados · H2 em arquivo, PostgreSQL em produção\
Thymeleaf · templates e fragmentos\
DadosGlobais · usuário logado e sino em toda tela\
pedido HTTP\
sem login: vai para /login\
Model\
HTML pronto

O pedido desce pelas camadas até o banco; a resposta volta como HTML montado pelo Thymeleaf com os dados do Model.

### 4.3 Pacotes

| Pacote (`br.ueg.tico`) | Responsabilidade | Classes principais |
| --- | --- | --- |
| `controle` | Recebe as requisições HTTP, chama os serviços e escolhe a tela | `AutenticacaoController`, `ProjetoController`, `CandidaturaController`, `ConfiguracoesController`, `TalentoController`, `FeedController`, `NotificacaoController` |
| `servico` | Regras de negócio e transações (`@Transactional`) | `UsuarioServico`, `ProjetoServico`, `CandidaturaServico`, `NotificacaoServico`, `Afinidade`, `RegraNegocioException` |
| `repositorio` | Acesso ao banco com Spring Data JPA | `UsuarioRepositorio`, `ProjetoRepositorio`, `CandidaturaRepositorio`, `NotificacaoRepositorio` |
| `modelo` | Entidades, objetos embutidos e enums | `Usuario`, `Projeto`, `Vaga`, `Candidatura`, `Notificacao`, `Objetivo`, `SituacaoCandidatura` |
| `formulario` | Objetos que recebem os formulários, com as regras de validação | `CadastroForm`, `ContaForm`, `ProjetoForm`, `VagaForm` |
| `configuracao` | Sessão, proteção das rotas e dados comuns às telas | `SessaoUsuario`, `AcessoInterceptor`, `ConfiguracaoWeb`, `DadosGlobais` |
| `dados` | Dados de exemplo, carga inicial e catálogos | `DadosExemplo`, `CargaInicial`, `Catalogos` |

### 4.4 Ciclo de uma requisição

Exemplo: o estudante envia a candidatura (POST `/projeto/1/candidatura`).

1. O `AcessoInterceptor` confere se a sessão tem um usuário válido; se não tiver, redireciona para `/login`.
2. O Spring chama `CandidaturaController.candidatar`, entregando o id do projeto, o id da vaga e a mensagem.
3. O controller chama `CandidaturaServico.candidatar`, que aplica as regras RN05 a RN09, calcula a afinidade e grava a candidatura numa transação.
4. O serviço pede ao `NotificacaoServico` uma notificação para o coordenador.
5. O controller responde com um redirecionamento para a página do projeto (padrão Post/Redirect/Get), levando um aviso por flash attribute.
6. O navegador abre a página; o `DadosGlobais` coloca no Model o usuário logado e as notificações, e o Thymeleaf monta o HTML com o selo “Candidatura enviada”.

### 4.5 Decisões de arquitetura

| Decisão | Motivo | Alternativa considerada |
| --- | --- | --- |
| Thymeleaf no servidor, em vez de front-end separado | Um projeto só, menos partes para manter no 2º período; o HTML continua abrindo direto no navegador | API REST + front em JavaScript (planejada como tarefa futura) |
| Login próprio com `HttpSession` + interceptor | Simples de entender e explicar; atende o MVP | Spring Security (tarefa N5, junto com CSRF) |
| H2 em arquivo no desenvolvimento | Não exige instalar banco; os dados ficam na pasta do projeto | MySQL local |
| `ddl-auto=update` em vez de migrações | O Hibernate cria as tabelas a partir das entidades | Flyway (tarefa futura, antes de dados reais) |
| Feed e editais ainda em memória | Não fazem parte do ciclo do MVP | Persistir no banco (#2199) |

## 5. Modelo de dados

Cinco entidades JPA viram tabelas no banco. As listas de valores (competências, idiomas, membros da equipe, parágrafos) são coleções embutidas (`@ElementCollection`) e ficam em tabelas auxiliares. O Hibernate cria e atualiza o esquema sozinho (`ddl-auto=update`).

> Diagrama: **A candidatura liga o estudante a uma vaga de um projeto** (modelo entidade-relacionamento · 5 entidades). Veja a imagem em [documentacao-tecnica.pdf](documentacao-tecnica.pdf).

Usuario · id (PK) · nome, email (único) · senhaHash (BCrypt) · objetivo (enum) · curso, período, câmpus, bio · configurações (embutidas) · habilidades (coleção) · idiomas (coleção) · participações (coleção)\
Projeto · id (PK) · título, resumo, descrição · categoria, câmpus, vigência · vagasAbertas, emAnalise · coordenador\_id (FK) · competências e equipe\
Vaga · id (PK) · título, cargaHoraria · quantidade · projeto\_id (FK) · habilidades (coleção)\
Candidatura · id (PK) · mensagem, afinidade · situação (enum) · enviadaEm, respondidaEm · estudante\_id (FK) · projeto\_id (FK) · vaga\_id (FK)\
Notificacao · id (PK) · tipo, texto, link · lida, criadaEm · destinatario\_id (FK)\
1 · N · 1 · N · 1 · N · 1 · N · N · 1 · 1 · N

Um usuário coordena N projetos, envia N candidaturas e recebe N notificações; cada projeto tem N vagas, e cada candidatura aponta para um estudante, um projeto e uma vaga.

### 5.1 Entidades

| Entidade (tabela) | Campos principais | Relacionamentos |
| --- | --- | --- |
| `Usuario` (`usuario`) | id, nome, email (único), senhaHash, objetivo, curso, período, câmpus, título, bio, links, disponibilidade, afinidade | habilidades, idiomas e participações (coleções); configurações (embutidas na própria tabela) |
| `Projeto` (`projeto`) | id, título, resumo, descrição, categoria, edital, câmpus, vigência, vagasAbertas, emAnalise | N:1 coordenador (`Usuario`); 1:N vagas (`Vaga`, cascade e orphanRemoval); parágrafos, competências, equipe e arquivos (coleções) |
| `Vaga` (`vaga`) | id, título, cargaHoraria, quantidade, descrição | N:1 projeto; habilidades exigidas (coleção) |
| `Candidatura` (`candidatura`) | id, mensagem, afinidade, situação, enviadaEm, respondidaEm | N:1 estudante (`Usuario`), N:1 projeto, N:1 vaga |
| `Notificacao` (`notificacao`) | id, tipo, ícone, texto, link, lida, criadaEm | N:1 destinatário (`Usuario`) |

### 5.2 Objetos embutidos e enumerações

| Tipo | Uso | Tabela |
| --- | --- | --- |
| `Habilidade` (nome, ícone) | Competências do usuário, do projeto e da vaga | `usuario_habilidade`, `projeto_habilidade`, `projeto_competencia`, `vaga_habilidade` |
| `Participacao` (projeto, papel, situação) | Linha do tempo do perfil; criada quando uma candidatura é aceita | `usuario_participacao` |
| `MembroEquipe` (nome, papel, descrição, avatar) | Equipe Atual do projeto | `projeto_membro` |
| `ConfiguracoesConta` (7 preferências) | Interruptores de Configurações | colunas da tabela `usuario` |
| `Objetivo` | PARTICIPAR ou RECRUTAR (modo da conta) | coluna `objetivo` |
| `SituacaoCandidatura` | ENVIADA, ACEITA ou RECUSADA | coluna `situacao` |

### 5.3 Dados de exemplo

Na primeira execução, com o banco vazio, a classe `CargaInicial` grava 17 usuários, 7 projetos com 15 vagas e 5 notificações. Todas as contas de exemplo usam a senha `tico1234`. Se o banco já tem usuários, nada é inserido. Editais, publicações do feed e avisos da comunidade ficam em memória (repositórios com listas Java).

## 6. Interface HTTP

Toda rota que muda dados usa POST e responde com redirecionamento (Post/Redirect/Get), para que recarregar a página não reenvie o formulário. Erros de validação devolvem a própria tela com as mensagens. Só as rotas marcadas como públicas abrem sem login.

| Método | Rota | Controller | Resposta |
| --- | --- | --- | --- |
| GET | `/` | `AutenticacaoController` | Redireciona para `/feed` (logado) ou `/login` |
| GET, POST | `/login` (pública) | `AutenticacaoController` | Tela de login; POST confere a senha e redireciona para `/feed` ou `/login?error` |
| GET | `/logout` (pública) | `AutenticacaoController` | Encerra a sessão; redireciona para `/login?logout` |
| GET, POST | `/cadastro` (pública) | `AutenticacaoController` | Tela de cadastro; POST cria a conta, entra e redireciona para `/feed?bemvindo` |
| GET | `/feed?sort=relevancia\|recentes\|vagas` | `FeedController` | `feed.html` |
| GET | `/perfil`, `/perfil/curriculo` | `PerfilController` | `perfil.html`, `curriculo.html` |
| GET | `/explorar` | `ExplorarController` | `explorar.html` |
| GET | `/projeto/{id}` | `ProjetoController` | `projeto-detalhes.html` (404 se não existe) |
| GET | `/meus-projetos` | `ProjetoController` | `meus-projetos.html` |
| GET, POST | `/projetos/novo` | `ProjetoController` | `projeto-form.html`; POST publica e redireciona para o projeto |
| GET, POST | `/projeto/{id}/editar` | `ProjetoController` | `projeto-form.html`; só o coordenador (403) |
| POST | `/projeto/{id}/excluir` | `ProjetoController` | Redireciona para `/meus-projetos`; só o coordenador |
| POST | `/projeto/{id}/candidatura` | `CandidaturaController` | Grava a candidatura; redireciona para o projeto com aviso |
| GET | `/candidaturas` | `CandidaturaController` | `minhas-candidaturas.html` |
| GET | `/projeto/{id}/candidaturas` | `CandidaturaController` | `candidaturas-projeto.html`; só o coordenador |
| POST | `/candidaturas/{id}/aceitar`, `/recusar` | `CandidaturaController` | Responde; redireciona para o painel |
| GET | `/talentos`, `/talentos/{id}` | `TalentoController` | `talentos.html`, `perfil-talento.html` |
| GET | `/editais?tipo=` | `EditalController` | `editais-eventos.html` |
| GET, POST | `/configuracoes`, `/configuracoes/salvar` | `ConfiguracoesController` | `configuracoes.html`; POST grava e redireciona para `?salvo` |
| GET | `/notificacoes` | `NotificacaoController` | `notificacoes.html` |
| POST | `/notificacoes/{id}/lida`, `/notificacoes/lidas` | `NotificacaoController` | 204 No Content (chamado por `fetch`) |
| GET | `/{pagina}.html` | `EnderecosAntigosController` | Redireciona os endereços do protótipo estático para as rotas novas |

Páginas de erro próprias: `error/404.html` (recurso inexistente) e `error/403.html` (ação permitida só ao coordenador).

## 7. Segurança

O MVP protege senhas, sessões e as ações de cada coordenador. A proteção contra envio de formulário por outro site (CSRF) ainda não existe e está planejada para antes da publicação aberta.

### 7.1 Autenticação

- **Senhas:** gravadas como hash BCrypt (`BCryptPasswordEncoder`, custo 10). O hash é de mão única: nem o sistema consegue ver a senha original. No login, `matches` compara a senha digitada com o hash.
- **Sessão:** após o login, só o id do usuário vai para a `HttpSession` (identificada pelo cookie `JSESSIONID`). A sessão antiga é descartada e uma nova é criada no login, o que evita fixação de sessão. Expira após 2 horas sem uso.
- **Mensagem de erro genérica:** o login não diz se o erro foi o e-mail ou a senha, para não revelar quais e-mails têm conta.

### 7.2 Autorização

| Nível | Mecanismo | Exemplo |
| --- | --- | --- |
| Login obrigatório | `AcessoInterceptor` roda antes de qualquer controller e redireciona para `/login` | Abrir `/feed` sem login |
| Dono do recurso | `ProjetoServico.buscarParaGerenciar` lança erro 403 se o usuário não é o coordenador | Outra conta abrindo `/projeto/1/editar` |
| Modo da conta | Serviços recusam a ação com `RegraNegocioException` | Conta no modo recrutar tentando se candidatar |
| Dono da notificação | `NotificacaoServico.marcarComoLida` só altera notificações do próprio usuário | Marcar a notificação de outra pessoa |

### 7.3 Validação de entrada

Todo formulário é validado no servidor com Bean Validation (`@NotBlank`, `@Email`, `@Size`, `@Min`, `@Max`, `@Pattern`), mesmo que o JavaScript já tenha validado. O Thymeleaf escapa todo texto exibido (`th:text`), o que impede que um nome ou mensagem com HTML seja executado na página de outra pessoa.

### 7.4 Limitações conhecidas

| Limitação | Risco | Tratamento planejado |
| --- | --- | --- |
| Sem token CSRF nos formulários | Um site malicioso poderia enviar um formulário em nome de quem está logado | Spring Security com CSRF (tarefa N5) |
| Contas de exemplo com senha conhecida | Qualquer pessoa entra como as contas de demonstração | Desativar a carga de exemplos em produção |
| Console do H2 habilitado no desenvolvimento | Acesso direto ao banco local | Já desligado no perfil `prod` |
| Sem limite de tentativas de login | Tentativa de senhas por força bruta | Bloqueio temporário após várias falhas |

## 8. Interface do usuário

São 16 telas em templates Thymeleaf que reaproveitam os mesmos fragmentos (cabeçalho, menu lateral, barra superior com o sino e janela de candidatura), definidos uma vez em `templates/fragmentos/layout.html`.

### 8.1 Telas

| Tela | Template | Quem vê | Função |
| --- | --- | --- | --- |
| Login | `login.html` | Visitante | Entrar; lista as contas de demonstração |
| Cadastro | `cadastro.html` | Visitante | Criar conta escolhendo o modo, com erros do servidor por campo |
| Feed | `feed.html` | Todos | Resumo do perfil, publicações, editais, talentos recomendados e projetos em alta |
| Explorar | `explorar.html` | Todos | Vitrine de projetos e talentos com busca e filtros; botão Publicar para quem recruta |
| Detalhes do projeto | `projeto-detalhes.html` | Todos | Descrição, competências, vagas, equipe e link de divulgação; candidatura ou barra do coordenador |
| Publicar / editar projeto | `projeto-form.html` | Coordenador | Formulário com vagas dinâmicas e exclusão com confirmação |
| Meus projetos | `meus-projetos.html` | Coordenador | Projetos coordenados com contadores de candidaturas e equipe |
| Candidaturas do projeto | `candidaturas-projeto.html` | Coordenador | Avaliar candidatos: afinidade, competências, mensagem, aceitar ou recusar |
| Minhas candidaturas | `minhas-candidaturas.html` | Estudante | Situação de cada candidatura enviada |
| Banco de talentos | `talentos.html` | Todos | Estatísticas, filtros e ordenação dos talentos |
| Perfil público | `perfil-talento.html` | Todos | Perfil de outra pessoa (usado também para avaliar candidatos) |
| Meu perfil | `perfil.html` | Todos | Dados, competências e linha do tempo de projetos |
| Currículo | `curriculo.html` | Todos | Currículo A4 a partir do perfil, impresso em PDF pelo navegador |
| Editais e eventos | `editais-eventos.html` | Todos | Bolsas, extensão, hackathons e mostras com prazo calculado |
| Configurações | `configuracoes.html` | Todos | Perfil, competências, modo da conta, preferências e senha |
| Notificações | `notificacoes.html` | Todos | Lista completa do sino |

O menu lateral muda conforme o usuário: “Meus Projetos” aparece para quem recruta ou coordena algum projeto, e “Minhas Candidaturas” para quem está no modo participar.

### 8.2 JavaScript

Um único arquivo (`static/script.js`), em JavaScript puro, organizado em 17 seções numeradas. Cada função só age se a página tiver os elementos dela.

| Seções | Conteúdo |
| --- | --- |
| 1 a 6 | Avisos (toast), menu no celular, animação de entrada, busca em tempo real, filtros, validação de formulários |
| 7 e 8 | Interações e nova publicação no feed (guardadas no `localStorage`) |
| 9 a 11 | Configurações, cadastro e login |
| 12 | Sino de notificações; marca como lida no servidor com `fetch` |
| 13 | Janela de candidatura: compara competências e envia o formulário ao servidor |
| 14 e 15 | Persistência do que ainda não vai ao servidor; currículo |
| 16 | Pequenas ações: copiar link, salvar projeto, confirmação antes de excluir, avisos do servidor |
| 17 | Formulário de projeto: adiciona, remove e renumera as vagas antes do envio |

### 8.3 Identidade visual e acessibilidade

A paleta “Argila & Tinta” usa Tijolo Queimado `#D46A4F` nos botões e destaques, Azul-Petróleo `#182229` no menu e nos títulos e Algodão `#F6F5F2` no fundo. Os títulos usam a fonte Bricolage Grotesque e o texto, Figtree. O `style.css` tem um sumário de 22 seções e não há `style=""` nos templates (classes utilitárias `u-*`).

Acessibilidade: link “Pular para o conteúdo” no início de cada tela, `aria-label` nos botões só com ícone, `aria-current` no item de menu ativo, foco visível, janela de candidatura com `role="dialog"` e fechamento por Esc, e os cartões de escolha do modo da conta funcionam pelo teclado.

## 9. Qualidade e testes

Os 26 testes automatizados passam no build de 26/12/2026 (Maven no NetBeans: 0 falhas, 0 erros). Eles sobem o Spring de verdade com um banco H2 só em memória e usam o MockMvc, que simula o navegador: faz a requisição, executa o controller e monta o HTML com o Thymeleaf. Cada teste roda numa transação desfeita no final, então um não interfere no outro.

| Classe | Testes | O que cobre |
| --- | --- | --- |
| `TelasTest` | 9 | Todas as telas abrem para estudante e coordenador; telas internas exigem login; botões certos para cada papel; Banco de Talentos só com quem participa; páginas 404; endereços antigos |
| `AutenticacaoTest` | 9 | Login certo e errado; sair invalida a sessão; cadastro válido (senha vira hash BCrypt), inválido e com e-mail repetido; configurações gravadas; troca de senha exige a atual; conta recém-criada abre todas as telas |
| `FluxoMvpTest` | 8 | Ciclo completo de candidatura aceita (vaga, equipe, perfil e notificações); candidatura recusada; regras RN05 a RN09; erro 403 para quem não coordena; publicar, editar e excluir projeto; vaga com candidaturas não sai; notificações lidas |

### 9.1 Verificações manuais

O arquivo `docs/roteiro-demonstracao.md` tem o roteiro da apresentação e uma lista de verificação por tela, com colunas para Chrome, Edge e celular. Em 26/12/2026 o ciclo completo foi executado no navegador (candidatura do Gabriel aceita pelo Ricardo), sem erros no console.

### 9.2 Pontos a cobrir

- Testes unitários isolados dos serviços, em especial do cálculo de afinidade.
- Testes do JavaScript (hoje verificado manualmente e com `node --check`).

## 10. Configuração, execução e implantação

### 10.1 Executar no computador

Requisitos: Java 17 ou mais novo e o Apache NetBeans (o Maven vem junto).

1. No NetBeans, **File > Open Project** e escolha a pasta `TICO` (a que tem o `pom.xml`).
2. **Run** (F6). Na primeira vez, o Maven baixa as bibliotecas.
3. Quando aparecer `Started TicoApplication` na janela Output, abra `http://localhost:8080`.
4. Entre com `gabriel.moura@ueg.br` ou `ricardo.albuquerque@ueg.br`, senha `tico1234`.

Pelo terminal: `mvn spring-boot:run`. Testes: o Build do NetBeans roda todos, ou `mvn test`.

### 10.2 Configuração

| Arquivo | Uso | Principais propriedades |
| --- | --- | --- |
| `application.properties` | Desenvolvimento | Porta `${PORT:8080}`; H2 em `./dados/tico`; `ddl-auto=update`; console do H2 em `/h2-console`; sessão de 2 h |
| `application-prod.properties` | Produção (perfil `prod`) | `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` vindos de variáveis de ambiente; cache do Thymeleaf ligado; console do H2 desligado |
| `src/test/resources/application.properties` | Testes | H2 em memória, recriado a cada execução |
| `.gitignore` | Git | Ignora `target/` (gerado pelo build) e `dados/` (banco local) |

Para voltar aos dados de exemplo: pare o servidor e apague a pasta `dados`.

### 10.3 Implantação

O `Dockerfile` compila o projeto com Maven numa primeira etapa e roda só o `.jar` numa imagem Java 17 enxuta, já com o perfil `prod` ativo. Para publicar no Render ou no Railway:

1. Criar um banco PostgreSQL no serviço.
2. Criar um serviço web a partir do repositório do GitHub (o serviço detecta o `Dockerfile`).
3. Definir as variáveis `DATABASE_URL` (formato `jdbc:postgresql://servidor:5432/banco`), `DATABASE_USERNAME` e `DATABASE_PASSWORD`.
4. O serviço informa a porta na variável `PORT`, que o TICO já lê.

### 10.4 Versionamento

O código fica no GitHub (branch `main`), com commits feitos pelo GitHub Desktop. As tarefas ficam no GAIO, no projeto TICO; o arquivo `docs/tarefas-mvp.md` relaciona cada tarefa ao que foi implementado.

## 11. Histórico de versões

| Versão | Data | Mudanças |
| --- | --- | --- |
| 0.2.0 (MVP) | 26/12/2026 | Banco H2 com JPA (5 entidades) e carga inicial; cadastro validado com escolha do modo da conta; login com sessão e BCrypt; proteção das telas internas; configurações gravadas; publicar, editar e excluir projetos com vagas; candidaturas no servidor; Minhas Candidaturas; painel do coordenador (aceitar/recusar); notificações por usuário; página 403; perfil `prod` com PostgreSQL e Dockerfile; 26 testes automatizados; arquivos do protótipo estático removidos da raiz |
| 0.1.0 | 25/12/2026 | Raiz transformada em projeto Maven/Spring Boot; telas convertidas para templates Thymeleaf com fragmentos; controllers, serviços e repositórios em memória; telas novas (perfil público, notificações, currículo); persistência da demonstração no `localStorage`; revisão de acessibilidade; 5 testes |
| 0.0.x (protótipo) | nov./dez. 2026 | Telas estáticas em HTML, CSS e JavaScript (feed, explorar, projeto, talentos, editais, perfil, configurações, login e cadastro) e identidade visual “Argila & Tinta” |

## 12. Roadmap e backlog

A próxima entrega é publicar o TICO na internet com proteção CSRF. A lista completa, com o texto pronto para o GAIO, está em `docs/tarefas-mvp.md`.

| Prioridade | Item | Tarefa | Situação |
| --- | --- | --- | --- |
| Alta | Publicar na internet (Render ou Railway com PostgreSQL) | N4 | Pendente |
| Alta | Spring Security com proteção CSRF | N5 | Pendente |
| Média | Afinidade calculada também no Banco de Talentos e nos recomendados | #2202 | Parcial |
| Média | Notificações de apoios e comentários | #2201 | Parcial |
| Média | Feed (publicações, apoios, comentários) no servidor | #2199 | Pendente |
| Média | Migrações de banco com Flyway | #2207 | Pendente |
| Média-baixa | Cancelar candidatura e fechar vaga | N6 | Pendente |
| Média-baixa | Upload da foto de perfil | #2204 | Pendente |
| Média-baixa | Currículo em PDF gerado no servidor (OpenPDF) | #2205 | Pendente |
| Média | Testes unitários dos serviços | #2209 | Parcial |
| Baixa | API REST em JSON e integração com o GAIO | #2208 | Pendente |

## Apêndice A. Pontos para a apresentação

Resumo dos conceitos que sustentam o projeto, para explicar com as próprias palavras.

| Tema | Explicação curta | Onde ver no código |
| --- | --- | --- |
| Spring Boot e Thymeleaf | Não competem: o Spring Boot é o servidor em Java; o Thymeleaf é o motor de templates que o Spring usa para trocar os atributos `th:` pelos dados e enviar o HTML pronto | `templates/*.html` |
| MVC | Controller recebe o pedido e escolhe a tela (View), o Model leva os dados até ela | `controle/` |
| Por que separar serviço e repositório | O serviço guarda as regras; o repositório só lê e grava. Trocar a memória pelo banco mudou só os repositórios | `servico/`, `repositorio/` |
| Injeção de dependência | O Spring cria os objetos e entrega cada dependência pelo construtor; nenhuma classe faz `new` de serviço | Construtores dos controllers |
| Spring Data JPA | Repositório é só uma interface; o Spring cria a consulta pelo nome do método (`findByEmailIgnoreCase`) | `UsuarioRepositorio` |
| Entidade e tabela | `@Entity` vira tabela, `@ManyToOne` vira chave estrangeira, `@ElementCollection` vira tabela auxiliar | `modelo/Projeto.java` |
| `@Transactional` | Tudo ou nada: aceitar uma candidatura muda vaga, equipe, perfil e notificação juntos, ou nada muda | `CandidaturaServico.responder` |
| Bean Validation | Regras escritas como anotações no formulário; `@Valid` confere e o `BindingResult` guarda os erros | `CadastroForm` |
| BCrypt | Hash de mão única com sal: a mesma senha gera hashes diferentes, e não dá para voltar à senha | `UsuarioServico.cadastrar` |
| Sessão | O servidor guarda o id do usuário numa “gaveta” ligada ao cookie do navegador | `SessaoUsuario` |
| Interceptor | Porteiro que roda antes de todo controller e manda para o login quem não entrou | `AcessoInterceptor` |
| `@ControllerAdvice` | Coloca no Model os dados que todas as telas usam (usuário, sino) | `DadosGlobais` |
| Post/Redirect/Get | Depois de um POST o servidor redireciona; F5 não reenvia o formulário | `CandidaturaController` |
| `fetch` | Usado só onde não precisa recarregar a página: marcar notificação como lida. O resto são formulários normais | `script.js`, seção 12 |
| Estrutura de dados | Listas (`List`) nas coleções das entidades, conjunto (`Set`) para as vagas já candidatadas e mapa (`Map`) nos catálogos e contadores | `Catalogos`, `ProjetoController.meusProjetos` |
| Testes | MockMvc simula o navegador sem abrir o servidor; o Build só passa se os 26 testes passarem | `src/test/java` |
