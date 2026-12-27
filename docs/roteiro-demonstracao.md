# Roteiro de demonstração e testes manuais do TICO

Este roteiro serve para duas coisas: **apresentar** o TICO (professor, orientador, banca) e **testar** as telas antes de cada entrega.

## Antes de começar

1. Para começar com os dados de exemplo limpos, apague a pasta `dados` do projeto (com o servidor parado).
2. Rode o projeto no NetBeans (**Run**) e espere a mensagem `Started TicoApplication`.
3. Abra **http://localhost:8080** no navegador. Para mostrar os dois lados ao mesmo tempo, use uma janela normal (estudante) e uma janela anônima (coordenador).

Contas (senha `tico1234` em todas): `gabriel.moura@ueg.br` (estudante), `ricardo.albuquerque@ueg.br` (coordena a Estufa IoT, `/projeto/1`).

---

## Roteiro da apresentação (12 a 15 minutos)

A ideia é mostrar o **ciclo completo do MVP**: publicar projeto → candidatar-se → aceitar → entrar na equipe.

| # | Quem | Tela | O que mostrar | O que falar |
| :-: | :--- | :--- | :--- | :--- |
| 1 | — | **Cadastro** | A escolha "Quero participar de projetos" ou "Quero montar a equipe do meu projeto"; enviar com um campo vazio e mostrar os erros. | Como no LinkedIn, a pessoa escolhe o que procura. As regras (@NotBlank, @Email...) são conferidas no servidor com Bean Validation. |
| 2 | — | **Login** | Senha errada (mensagem de erro) e depois a certa, com o Gabriel. | A senha fica gravada como hash BCrypt, nunca em texto. A sessão guarda só o id do usuário. |
| 3 | Gabriel | **Feed e Explorar** | Feed, busca por "Java", abrir a Estufa. | As telas vêm prontas do servidor (Spring + Thymeleaf). |
| 4 | Gabriel | **Detalhes do Projeto** | **Candidatar-se** à vaga de Backend: comparação de competências (100%), mensagem, enviar. O botão vira "Candidatura enviada". | A candidatura é gravada no banco H2. A afinidade é calculada no servidor (classe `Afinidade`). |
| 5 | Gabriel | **Minhas Candidaturas** | A candidatura "Aguardando resposta". | |
| 6 | Ricardo | **Sino e Meus Projetos** | O sino com a notificação da candidatura; Meus Projetos com "1 aguardando resposta". | Cada usuário tem as próprias notificações, geradas pelo `CandidaturaServico`. |
| 7 | Ricardo | **Candidaturas do Projeto** | Abrir o perfil do candidato e **Aceitar na equipe**. A vaga vira "Preenchida". | Só o coordenador vê esta tela: outra pessoa recebe a página 403. |
| 8 | Gabriel | **Sino, Projeto e Perfil** | Notificação "foi aceita", o nome na Equipe Atual e o projeto na linha do tempo do perfil. | Uma ação do coordenador atualiza a vaga, a equipe, o perfil e as notificações de uma vez (`@Transactional`). |
| 9 | Ricardo | **Publicar Projeto** | Criar um projeto com duas vagas (adicionar e remover vaga), publicar, editar o título. | Formulário validado no servidor; as vagas viram uma lista `List<VagaForm>`. |
| 10 | Gabriel | **Configurações** | Trocar as habilidades e o modo da conta, salvar, recarregar. | Tudo fica no banco; reiniciar o servidor não apaga nada. |
| 11 | — | **h2-console** | Mostrar as tabelas `USUARIO`, `PROJETO`, `VAGA`, `CANDIDATURA`. | O Hibernate criou as tabelas a partir das classes `@Entity`. |
| 12 | — | **NetBeans** | Rodar o **Build** e mostrar "Tests run: 26, Failures: 0". | Testes automáticos com MockMvc cobrem o ciclo inteiro. |

---

## Lista de verificação por tela

Marque cada item em cada navegador. ✅ funcionou · ❌ problema (anote embaixo) · — não se aplica.

### Todas as telas
| Verificação | Chrome | Edge | Celular |
| :--- | :-: | :-: | :-: |
| Abre sem erro e com o CSS (cores, fontes, ícones) | | | |
| Itens do menu levam às telas certas; o item atual fica destacado | | | |
| Sino abre, fecha com Esc e com clique fora, marca como lida | | | |
| Tab: o primeiro item é "Pular para o conteúdo" e o foco aparece em tudo | | | |
| Menu de três linhas abre e fecha em telas de até 768 px | | | |
| Nenhum erro no Console (F12) | | | |

### Login e Cadastro
| Verificação | Chrome | Edge | Celular |
| :--- | :-: | :-: | :-: |
| Sem login, qualquer tela interna volta para o login | | | |
| Senha errada mostra "E-mail ou senha incorretos" | | | |
| Entrar leva ao Feed; "Sair" volta ao login com a mensagem "Você saiu" | | | |
| Cadastro: escolha do modo da conta destacada; erros do servidor embaixo de cada campo | | | |
| Cadastro com e-mail já usado mostra o erro no campo e-mail | | | |
| Cadastro certo já entra no Feed com "Conta criada! Bem-vindo(a)" | | | |

### Feed
| Verificação | Chrome | Edge | Celular |
| :--- | :-: | :-: | :-: |
| Apoiar muda o contador e continua apoiado após recarregar | | | |
| Comentário com Enter aparece e continua após recarregar | | | |
| Nova publicação aparece no topo e continua após recarregar | | | |
| Pílulas Relevantes / Recentes / Vagas mudam a lista | | | |
| Widgets levam ao edital, ao perfil do talento e ao projeto certos | | | |

### Explorar, Projeto e Talentos
| Verificação | Chrome | Edge | Celular |
| :--- | :-: | :-: | :-: |
| Busca e pílulas filtram; "Limpar busca" volta tudo | | | |
| "Ver Vagas" abre o projeto certo na lista de vagas | | | |
| Candidatura: comparação de competências, erro com menos de 20 letras, aviso de enviada | | | |
| Após enviar, aparece "Candidatura enviada" (também após recarregar e em outro navegador) | | | |
| Coordenador: barra com Gerenciar candidaturas e Editar projeto; sem botão de candidatura | | | |
| Painel: aceitar diminui a vaga, coloca na equipe e avisa o estudante; recusar avisa o estudante | | | |
| Publicar projeto: adicionar e remover vagas; erros aparecem; projeto novo aparece em Explorar | | | |
| Editar e excluir projeto (excluir pede confirmação) | | | |
| Outra conta abrindo `/projeto/1/editar` vê a página 403 | | | |
| Projeto em análise mostra o aviso e os botões desativados | | | |
| Salvar projeto liga/desliga e é lembrado | | | |
| Filtros e ordenação do Banco de Talentos; estado vazio com "Limpar filtros" | | | |
| Perfil público abre pelo "Ver Perfil" e o Voltar retorna | | | |
| `/projeto/999` e `/talentos/999` mostram a página 404 | | | |

### Editais, Perfil, Currículo e Configurações
| Verificação | Chrome | Edge | Celular |
| :--- | :-: | :-: | :-: |
| Filtros de editais e contadores das pílulas; `?tipo=bolsas` já abre filtrado | | | |
| Linha do tempo do perfil leva aos projetos | | | |
| Currículo: seções somem/aparecem; impressão mostra só a folha | | | |
| Configurações: salvar volta com "Configurações salvas no servidor!" e os dados mudam no perfil | | | |
| Interruptores, habilidades e modo da conta continuam após recarregar e após reiniciar o servidor | | | |
| Trocar senha: senha atual errada mostra erro; a nova senha funciona no login | | | |

---

## Problemas encontrados

Anote aqui e crie uma tarefa no GAIO para cada um.

| Data | Tela | Navegador | Problema | Tarefa no GAIO |
| :--- | :--- | :--- | :--- | :--- |
| | | | | |
