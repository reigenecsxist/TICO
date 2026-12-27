# Tarefas do MVP do TICO

Este arquivo registra o trabalho do MVP para ser lançado no GAIO (projeto TICO, id 53).
**Nada daqui foi inserido no GAIO ainda.** Cada tarefa já tem o texto pronto para o campo de descrição.

O MVP é o menor sistema em que o ciclo principal funciona de ponta a ponta, com usuários reais e dados que não somem:

> quem coordena publica um projeto com vagas → o estudante se cadastra e encontra o projeto → se candidata → o coordenador vê a candidatura e aceita ou recusa → o estudante recebe a resposta e entra na equipe.

Legenda de prioridade do GAIO: 1 = Alta, 2 = Média-Alta, 3 = Média, 4 = Média-Baixa, 5 = Baixa.

---

## Parte 1: tarefas que já existem no GAIO e foram feitas no MVP

Sugestão: mover para **Em Progresso** (para o professor avaliar) ou **Concluída**.

| GAIO | Tarefa | Situação | O que foi feito |
|---|---|---|---|
| #2196 | Cadastro de usuários com validação no servidor | Feita | `CadastroForm` com `@NotBlank`, `@Email`, `@Size`, `@NotNull`; `@Valid` + `BindingResult` no `AutenticacaoController`; erros embaixo de cada campo (`th:errors`); e-mail repetido recusado; conta gravada no banco. **Diferença do texto original:** aceita qualquer e-mail (a tela já dizia "institucional ou pessoal"), em vez de só `@ueg.br`. |
| #2197 | Login com sessão no lugar do usuário fixo | Feita | Login confere e-mail e hash BCrypt (`spring-security-crypto`); id do usuário guardado na `HttpSession` (`SessaoUsuario`); `AcessoInterceptor` manda para `/login` quem não entrou; sessão trocada no login; `/logout` invalida. |
| #2198 | Salvar edição do perfil e das configurações | Feita | `ContaForm` validado; nome, título, e-mail, câmpus, curso e período, bio, habilidades, links, modo da conta e os 7 interruptores gravados no banco; troca de senha exige a senha atual. |
| #2200 | Registro das candidaturas a vagas no servidor | Feita | Entidade `Candidatura` (ENVIADA, ACEITA, RECUSADA); POST `/projeto/{id}/candidatura`; regras: sem repetir, não no próprio projeto, não em projeto pausado, mensagem com 20 caracteres ou mais; afinidade calculada no servidor; tela **Minhas Candidaturas**; botão vira "Candidatura enviada". |
| #2203 | Cadastro, edição e exclusão de projetos e vagas | Feita | `ProjetoForm` + `VagaForm` validados; tela `projeto-form.html` (publicar e editar) com vagas adicionadas e removidas pelo JavaScript; só o coordenador edita e exclui (senão, página 403); vaga com candidaturas não pode ser removida. |
| #2206 | Persistência com JPA e banco H2 | Feita | Entidades `Usuario`, `Projeto`, `Vaga`, `Candidatura`, `Notificacao`; repositórios viraram interfaces `JpaRepository`; H2 gravado em arquivo (`dados/tico.mv.db`); `CargaInicial` insere os exemplos só com o banco vazio; console do H2 em `/h2-console`. Editais, posts do feed e avisos continuam em memória. |
| #2201 | Notificações geradas e marcadas como lidas no servidor | Feita em parte | Notificações agora são do banco e de cada usuário; geradas quando chega uma candidatura e quando ela é respondida; marcar como lida (uma ou todas) por `fetch`. **Falta:** notificar apoios e comentários (depende da #2199). |
| #2202 | Cálculo de afinidade entre talentos e vagas | Feita em parte | Classe `Afinidade` no servidor, usada na candidatura (fica gravada) e no painel do coordenador. **Falta:** usar no Banco de Talentos e nos pares recomendados (ainda usam o número fixo dos exemplos) e os testes unitários do cálculo. |
| #2207 | Migração do banco para PostgreSQL | Feita em parte | Perfil `application-prod.properties` com usuário e senha vindos de variáveis de ambiente, driver do PostgreSQL no `pom.xml` e `Dockerfile`. **Falta:** Flyway e publicar de fato (tarefa nova N4). |
| #2209 | Testes automatizados dos serviços e formulários | Feita em parte | 26 testes com MockMvc em 3 classes (`TelasTest`, `AutenticacaoTest`, `FluxoMvpTest`) cobrindo login, cadastro, configurações, candidatura, painel e CRUD de projeto. **Falta:** testes unitários dos serviços isolados. |

Continuam pendentes, fora do MVP: #2199 (feed no servidor), #2204 (upload da foto), #2205 (PDF no servidor) e #2208 (API REST).

---

## Parte 2: tarefas novas para inserir no GAIO

### N1. Tipo de conta escolhido no cadastro (participar ou montar equipe)

- **Situação:** feita
- **Prioridade:** 2 (Média-Alta) · **Complexidade:** 2 · **Tempo estimado:** 1 dia · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>No cadastro, a pessoa escolhe o que procura no TICO, como no LinkedIn ("procurando oportunidade" ou "recrutando"): <strong>Quero participar de projetos</strong> ou <strong>Quero montar a equipe do meu projeto</strong>. O sistema funciona sozinho, sem depender do GAIO para saber quem é professor ou aluno, e o modo pode ser trocado a qualquer momento em Configurações.</p>
<p>Implementar com um enum <code>Objetivo</code> (PARTICIPAR, RECRUTAR) no <code>Usuario</code>. Quem está no modo participar aparece no Banco de Talentos e vê o botão de candidatura e o menu Minhas Candidaturas. Quem está no modo montar equipe pode publicar projetos e vê o menu Meus Projetos. O coordenador de um projeto sempre consegue gerenciá-lo, em qualquer modo.</p>

### N2. Painel do coordenador: aceitar ou recusar candidaturas

- **Situação:** feita
- **Prioridade:** 1 (Alta) · **Complexidade:** 3 · **Tempo estimado:** 2 a 3 dias · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>Criar a tela Meus Projetos (/meus-projetos), com os projetos que a pessoa coordena e a contagem de candidaturas aguardando resposta, e o painel de candidaturas de cada projeto (/projeto/{id}/candidaturas): foto, curso e câmpus do candidato, link para o perfil, competências, afinidade com a vaga, mensagem e os botões Aceitar e Recusar.</p>
<p>Ao aceitar: a quantidade da vaga diminui, o estudante entra na Equipe Atual do projeto e na linha do tempo do perfil dele, e recebe uma notificação. Ao recusar: o estudante é avisado. Só o coordenador pode responder (os outros recebem a página 403) e cada candidatura só pode ser respondida uma vez.</p>

### N3. Barra do coordenador na página do projeto

- **Situação:** feita
- **Prioridade:** 3 (Média) · **Complexidade:** 1 · **Tempo estimado:** 1 hora · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>Quando quem abre a página do projeto é o próprio coordenador, mostrar no topo uma barra com o número de candidaturas aguardando resposta e os botões Gerenciar candidaturas e Editar projeto, no lugar dos botões de candidatura.</p>

### N4. Publicar o TICO na internet (Render ou Railway com PostgreSQL)

- **Situação:** pendente (precisa de uma conta no serviço de hospedagem)
- **Prioridade:** 2 (Média-Alta) · **Complexidade:** 3 · **Tempo estimado:** 1 dia · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>Publicar o sistema para o professor e os colegas testarem sem rodar no computador de ninguém. O projeto já tem o Dockerfile e o perfil prod: criar o serviço web e um banco PostgreSQL no Render (ou Railway), apontando para o repositório do GitHub.</p>
<p>Definir as variáveis de ambiente: SPRING_PROFILES_ACTIVE=prod, DATABASE_URL no formato jdbc:postgresql://servidor:5432/banco, DATABASE_USERNAME e DATABASE_PASSWORD. Conferir o cadastro, o login e uma candidatura no endereço publicado e anotar o link no readme.</p>

### N5. Proteção contra envio de formulário de outro site (CSRF) e Spring Security

- **Situação:** pendente
- **Prioridade:** 3 (Média) · **Complexidade:** 3 · **Tempo estimado:** 2 a 3 dias · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>Hoje o login é feito à mão com HttpSession e um interceptor, o que é suficiente para o MVP. Antes de publicar para muita gente, trocar pelo Spring Security: formulário de login dele, sessão gerenciada por ele e proteção CSRF (o Thymeleaf coloca o token escondido nos formulários sozinho).</p>
<p>Manter o BCrypt que já está em uso, para as senhas cadastradas continuarem funcionando, e adaptar os testes para usar o login do Spring Security.</p>

### N6. Cancelar candidatura e fechar vaga

- **Situação:** pendente
- **Prioridade:** 4 (Média-Baixa) · **Complexidade:** 2 · **Tempo estimado:** 1 dia · **Tipo:** Desenvolvimento

**Descrição para o GAIO:**

<p>Permitir que o estudante cancele uma candidatura que ainda não foi respondida (botão em Minhas Candidaturas) e que o coordenador feche uma vaga sem precisar editar o projeto inteiro. O coordenador recebe uma notificação quando uma candidatura é cancelada.</p>

---

## Ordem sugerida para lançar no GAIO

1. Criar N1, N2 e N3 já em **Em Progresso** (feitas, aguardando avaliação do professor).
2. Mover #2196, #2197, #2198, #2200, #2203 e #2206 para **Em Progresso**.
3. Deixar #2201, #2202, #2207 e #2209 em **Em Progresso** com um comentário dizendo o que falta (tabela da Parte 1).
4. Criar N4, N5 e N6 em **Pendente**.
