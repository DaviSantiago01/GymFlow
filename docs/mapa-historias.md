# Mapa de histórias do GymFlow

O mapa organiza as jornadas por perfil, com passos e histórias. O [quadro visual em PDF](mapa-historia-usuario.pdf) apresenta as jornadas em páginas separadas. As histórias e os critérios abaixo preservam o detalhamento do projeto, e os cartões do quadro visual desdobram ou resumem essas histórias. As regras citadas nos critérios de aceitação estão em [dominio.md](dominio.md). A distribuição por releases registrada aqui é um planejamento e deve ser validada pela equipe.

## Backbone e tarefas

| Jornada | Passos |
| --- | --- |
| J01. Entrar na academia | Criar conta; entrar no sistema; consultar a adesão; acompanhar mensalidades |
| J02. Usar um armário | Consultar armários; escolher data e horário; acompanhar a reserva; encerrar e consultar histórico |
| J03. Prescrever e acompanhar o treino | Montar o plano; consultar o treino; registrar a execução; acompanhar a evolução |
| J04. Acompanhar a evolução física | Registrar avaliação; comparar resultados; definir metas; consultar progresso |
| J05. Avaliar o atendimento | Consultar treinos; avaliar o professor; gerenciar a avaliação; consultar o perfil |
| J06. Treinar em grupo | Criar e convidar; responder convite; propor treino; confirmar presença |
| J07. Gerenciar alunos e frequência | Cadastrar aluno; acompanhar cadastro; registrar acesso; consultar frequência |
| J08. Gerenciar planos e equipe | Cadastrar planos; acompanhar cobranças; gerenciar profissionais; vincular e organizar |
| J09. Cuidar dos equipamentos | Cadastrar; acompanhar e inspecionar; tratar problemas; gerenciar manutenção |
| J10. Organizar aulas e desafios | Organizar aulas; inscrever-se em aula; criar desafios; acompanhar desafios |
| J11. Analisar resultados e receber recomendações | Gerar relatórios; comparar e exportar; receber recomendações; analisar sugestões |

## Releases

| Release | Objetivo | Histórias |
| --- | --- | --- |
| MVP | O aluno usa a academia pelo sistema: cria a conta, garante o armário, avalia o professor e treina com colegas. | H01, H02, H03, H04 |
| Release 2 | Treino e evolução acompanhados pelo professor, com a parte financeira básica. | H05, H06, H07, H08, H09, H10 |
| Release 3 | Gestão completa da unidade e uso dos dados para decidir. | H11 a H17 |

## MVP

### H01. Criar conta de aluno (J01)

Como **visitante**, quero **criar minha conta de aluno com nome, usuário e senha**, para **usar os serviços da academia pelo sistema**.

Critérios de aceitação:
1. Com nome, usuário e senha válidos e confirmação igual à senha, a conta é criada e o aluno já consegue entrar (RN01).
2. O usuário é guardado em minúsculas e sem espaços nas pontas; usuário fora do padrão é recusado (RN01).
3. Usuário já usado por outro aluno é recusado com a mensagem "Este nome de usuário já está em uso" (RN02).
4. Senha com menos de 8 caracteres ou confirmação diferente impede a criação, e nada é gravado (RN01).
5. A nova conta tem só o papel de aluno (RN03).

Cenários: [conta-aluno.feature](../dominio-core/src/test/resources/features/conta-aluno.feature). Tela: `/cadastro`.

### H02. Reservar e liberar armário (J02)

Como **aluno**, quero **reservar um armário do vestiário para o horário do meu treino e liberá-lo quando terminar**, para **guardar meus pertences sem disputar armário com outros alunos**.

Critérios de aceitação:
1. O aluno escolhe armário, data, hora cheia de início e duração de uma a três horas entre 06h e 22h; horários no passado são recusados (RN06).
2. Um armário não aceita reservas sobrepostas, mas o intervalo seguinte continua disponível (RN04).
3. Quem já tem reserva em uso ou agendada não reserva outro armário (RN05).
4. No horário de término a reserva vence e o armário fica livre, com o encerramento igual ao término (RN07).
5. O responsável cancela antes do início ou encerra o uso depois do início; outro aluno não consegue, e reserva finalizada não muda mais (RN08).

Cenários: [reserva-armario.feature](../dominio-core/src/test/resources/features/reserva-armario.feature). Telas: `/core/armario/pesquisa`, `/core/armario/:id/visualizacao`, `/core/reserva-armario/:id/confirmacao`, `/core/reserva-armario/acompanhamento` e `/core/reserva-armario/pesquisa` (histórico).

### H03. Avaliar o professor de um treino concluído (J05)

Como **aluno**, quero **dar notas ao professor que conduziu um treino que concluí**, para **que a academia e os colegas conheçam a qualidade do atendimento**.

Critérios de aceitação:
1. A avaliação exige as cinco notas inteiras de 0 a 5; o comentário é opcional e tem até 500 caracteres (RN09, RN10).
2. Cada treino recebe uma única avaliação, e a avaliação excluída não pode ser refeita (RN11).
3. Só o aluno do treino avalia, e só depois que o treino terminou (RN12).
4. Só o autor altera ou exclui a avaliação; a data de criação é mantida na alteração (RN12).
5. O perfil do professor mostra a média geral, as médias por critério e as dez avaliações mais recentes, ou "Sem avaliações" (RN13).

Cenários: [avaliacao-professor.feature](../dominio-core/src/test/resources/features/avaliacao-professor.feature). Telas: `/core/treino/pesquisa`, `/core/treino/:id/avaliacao`, `/core/avaliacao-professor/:id/visualizacao`, `/core/avaliacao-professor/:id/edicao`, `/core/professor/pesquisa` e `/core/professor/:id/visualizacao`.

### H04. Treinar em grupo (J06)

Como **aluno**, quero **organizar um grupo com colegas e propor treinos com um professor**, para **treinar acompanhado e saber com antecedência quem vai comparecer**.

Critérios de aceitação:
1. O aluno cria o grupo com nome de até 60 caracteres, vira organizador e já participa (RN14, RN15).
2. O organizador convida só alunos da mesma academia, sem convites repetidos; o convidado aceita ou recusa o próprio convite (RN16).
3. O treino é proposto em hora cheia, com mais de uma hora de antecedência e com um professor livre e dentro da jornada; todos os membros recebem convite e o organizador já fica confirmado (RN17, RN18).
4. O membro confirma a presença até o prazo, uma hora antes do início; depois disso os pendentes expiram (RN19, RN20).
5. A presença pode ser cancelada até uma hora antes; quem tem presença confirmada não sai do grupo; o organizador encerra o grupo e os treinos futuros são cancelados (RN21, RN22).

Cenários: [grupos-treino.feature](../dominio-core/src/test/resources/features/grupos-treino.feature). Telas: `/core/grupo-treino/pesquisa`, `/core/grupo-treino/criacao`, `/core/grupo-treino/:id/visualizacao`, `/core/grupo-treino/:id/agenda`, `/core/grupo-treino/convites-treino` e `/core/grupo-treino/:id/treinos/:treino/visualizacao`.

## Release 2

### H05. Prescrever plano de treino (J03)

Como **professor**, quero **montar e revisar o plano de treino do aluno com exercícios, séries, repetições, carga e intervalo**, para **orientar a rotina dele na academia**.

Critérios de aceitação:
1. O plano só é ativado com pelo menos uma divisão, cada divisão com exercícios, sem exercício repetido na mesma divisão e com frequência igual aos dias cadastrados.
2. Séries, repetições, carga e intervalo respeitam os limites da academia e a faixa do objetivo do aluno.
3. O aluno tem um único plano ativo; o novo plano substitui o anterior, que continua consultável.
4. Só o personal responsável altera ou encerra o plano, e cada alteração cria uma nova versão.

Cenários: `plano-de-treino.feature`.

### H06. Registrar a execução dos exercícios (J03)

Como **aluno**, quero **registrar as cargas e repetições que fiz em cada exercício**, para **acompanhar minha evolução e receber sugestão de progressão**.

Critérios de aceitação:
1. A execução só é aceita no plano ativo do próprio aluno, para exercício da divisão do dia.
2. Cada execução guarda data, exercício, séries, repetições e carga, sem sobrescrever as anteriores, e respeita os limites do plano.
3. Execuções consecutivas no limite superior geram sugestão de progressão de carga.

Cenários: `execucao-de-exercicio.feature`.

### H07. Registrar avaliação física (J04)

Como **professor**, quero **registrar peso, altura e medidas do aluno**, para **comparar avaliações e identificar a evolução**.

Critérios de aceitação:
1. Peso, altura e medidas respeitam os limites da academia, e a data não pode ser futura nem anterior à última avaliação.
2. O IMC é calculado e classificado pelas faixas da academia.
3. Cada avaliação é comparada com a anterior, com diferença absoluta, percentual e tendência.
4. Correções criam nova versão e preservam os dados anteriores.

Cenários: `avaliacao-fisica.feature`.

### H08. Definir metas de evolução (J04)

Como **professor**, quero **definir metas com prazo para o aluno**, para **orientar o treino e avaliar se o objetivo foi cumprido**.

Critérios de aceitação:
1. A meta tem indicador já avaliado, valor desejado positivo e diferente do atual e período ainda não encerrado.
2. Não há duas metas ativas no mesmo período.
3. O cumprimento é calculado a partir das avaliações físicas, e a meta atingida registra a data.

Cenários: `meta.feature`.

### H09. Gerenciar planos e mensalidades (J01, J08)

Como **gestor**, quero **cadastrar planos, vincular alunos e controlar as mensalidades**, para **manter a cobrança da academia em dia**.

Critérios de aceitação:
1. O plano tem nome, valor positivo e duração válida, sem repetir nome e duração de outro plano ativo.
2. O aluno tem uma única adesão ativa, que gera as mensalidades de cada período sem duplicar.
3. Mensalidade vencida fica atrasada com multa e juros; o pagamento quita e o estorno reabre, sempre com histórico.
4. Troca e cancelamento preservam a adesão anterior e as mensalidades.

Cenários: `planos-mensalidades.feature` e `recorrencia-planos.feature`.

### H10. Gerenciar profissionais (J08)

Como **gestor**, quero **cadastrar professores e personal trainers com especialidades e disponibilidade**, para **organizar a equipe e os atendimentos**.

Critérios de aceitação:
1. CPF e CREF são válidos e não se repetem.
2. A disponibilidade semanal não tem faixas sobrepostas no mesmo dia e respeita a carga semanal máxima.
3. Só personal trainer é vinculado a aluno, com no máximo um vínculo ativo por aluno.
4. Profissional inativo não recebe vínculos; quem tem vínculo ativo não pode ser inativado.

Cenários: `profissionais.feature`.

## Release 3

| História | Enunciado | Critérios principais | Cenários |
| --- | --- | --- | --- |
| H11. Cuidar dos equipamentos (J09) | Como gestor, quero registrar equipamentos, inspeções, problemas e ordens de manutenção, para manter os aparelhos seguros. | Inspeção reprovada ou problema crítico interditam o equipamento; ordem concluída resolve o problema; equipamento com histórico não é excluído, só inativado. | `equipamento.feature`, `registro-equipamento.feature`, `problema-equipamento.feature`, `ordem-manutencao.feature` |
| H12. Agendar aulas (J10) | Como gestor, quero montar a grade de aulas coletivas, para que os alunos se inscrevam. | Professor sem choque de horário; limite de vagas respeitado. | `aula.feature` |
| H13. Participar de desafios (J10) | Como aluno, quero me inscrever em desafios com metas, para me manter motivado. | Vigência mínima de sete dias; inscrição até cinco dias após o início; avaliação trancada depois de 48 horas. | `desafio.feature` |
| H14. Gerar relatórios (J11) | Como gestor, quero relatórios de matrículas, frequência e receita por período, para tomar decisões. | Valores congelados na geração; comparação com o período anterior; dados pessoais mascarados. | `relatorios.feature` |
| H15. Receber recomendações (J11) | Como aluno, quero sugestões de treino, horário e aula de acordo com meu perfil, para treinar melhor. | Ajustes de treino passam pelo professor; o aluno aceita ou recusa. | `recomendacoes.feature` |
| H16. Cadastrar alunos pela administração (J07) | Como gestor, quero cadastrar, bloquear e reativar alunos, para manter o cadastro correto. | CPF e e-mail únicos; menor de idade exige responsável; alterações ficam no histórico. | especificado em F005 |
| H17. Controlar a entrada (J07) | Como gestor, quero registrar entradas e saídas, para acompanhar a frequência. | Aluno bloqueado ou sem matrícula ativa não entra; tempo de permanência calculado. | especificado em F006 |

## Quadro visual por jornada

O [PDF do mapa da história do usuário](mapa-historia-usuario.pdf) apresenta os perfis, as jornadas, os passos e as histórias abaixo de cada passo. Os cartões são resumos e desdobramentos das histórias anteriores, escritos para leitura do quadro. Cada código F identifica a especificação relacionada.

### Entrar na academia

**Perfil:** Visitante e aluno

**Criar conta** — F002

- Como visitante, quero criar minha conta para acessar os serviços da academia.

**Entrar no sistema** — F002

- Como aluno, quero entrar com minhas credenciais para acessar minha área.

**Consultar minha adesão** — F007

- Como aluno, quero consultar meu plano para saber se minha matrícula está ativa.

**Acompanhar mensalidades** — F007

- Como aluno, quero consultar minhas mensalidades para saber o que vence e evitar atraso.

### Usar um armário

**Perfil:** Aluno

**Consultar armários** — F001

- Como aluno, quero consultar os armários disponíveis para escolher onde guardar meus pertences.

**Escolher data e horário** — F001

- Como aluno, quero escolher data, hora e duração para reservar durante meu treino.

**Acompanhar a reserva** — F001

- Como aluno, quero consultar minha reserva para saber quando começa e quanto tempo resta.
- Como aluno, quero cancelar minha reserva para liberar o horário quando não puder ir.

**Encerrar e consultar histórico** — F001

- Como aluno, quero encerrar o uso para liberar o armário quando terminar o treino.
- Como aluno, quero consultar reservas anteriores para conferir quando e quais armários usei.

### Prescrever e acompanhar o treino

**Perfil:** Professor e aluno

**Montar o plano** — F003

- Como professor, quero montar um plano com exercícios e séries para orientar o aluno.

**Consultar o treino** — F003

- Como aluno, quero consultar meu plano de treino para saber quais exercícios realizar.

**Registrar a execução** — F003

- Como aluno, quero registrar cargas e repetições para guardar o que fiz no treino.

**Acompanhar evolução** — F003

- Como professor, quero acompanhar as execuções para avaliar a evolução das cargas.

### Acompanhar a evolução física

**Perfil:** Professor e aluno

**Registrar avaliação** — F004

- Como professor, quero registrar peso, altura e medidas para avaliar o aluno.

**Comparar resultados** — F004

- Como professor, quero comparar avaliações para identificar a evolução do aluno.

**Definir metas** — F004

- Como professor, quero definir metas com prazo para orientar a evolução do aluno.

**Consultar progresso** — F004

- Como aluno, quero consultar avaliações e metas para acompanhar minha evolução.

### Avaliar o atendimento

**Perfil:** Aluno

**Consultar treinos** — F017

- Como aluno, quero consultar meus treinos concluídos para escolher qual avaliar.

**Avaliar professor** — F017

- Como aluno, quero avaliar o professor de um treino para registrar minha experiência.

**Gerenciar avaliação** — F017

- Como aluno, quero consultar, editar ou excluir minha avaliação para manter meu registro atualizado.

**Consultar perfil** — F017

- Como aluno, quero consultar as avaliações do professor para conhecer o atendimento.

### Treinar em grupo

**Perfil:** Aluno

**Criar e convidar** — F018

- Como aluno, quero criar um grupo e convidar colegas para treinar acompanhado.

**Responder convite** — F018

- Como aluno convidado, quero aceitar ou recusar um convite para controlar minha participação.

**Propor treino** — F018

- Como organizador, quero propor um treino com professor para reunir o grupo.

**Confirmar presença** — F018

- Como integrante, quero confirmar ou cancelar minha presença para informar se vou ao treino.

### Gerenciar alunos e frequência

**Perfil:** Gestor

**Cadastrar aluno** — F005

- Como gestor, quero cadastrar os dados do aluno para manter seu registro na academia.

**Acompanhar cadastro** — F005

- Como gestor, quero consultar e atualizar dados ou bloquear um aluno para manter o cadastro correto.

**Registrar acesso** — F006

- Como gestor, quero registrar entradas e saídas para controlar o acesso à academia.

**Consultar frequência** — F006

- Como gestor, quero consultar frequência e permanência para acompanhar a utilização da academia.

### Gerenciar planos e equipe

**Perfil:** Gestor

**Cadastrar planos** — F007

- Como gestor, quero cadastrar e atualizar planos para oferecer opções de matrícula.

**Acompanhar cobranças** — F007

- Como gestor, quero gerenciar adesões e mensalidades para acompanhar pagamentos.

**Gerenciar profissionais** — F008

- Como gestor, quero cadastrar e atualizar profissionais para organizar a equipe.

**Vincular e organizar** — F008

- Como gestor, quero registrar disponibilidade e vincular personal ao aluno para organizar atendimentos.

### Cuidar dos equipamentos

**Perfil:** Gestor

**Cadastrar equipamentos** — F009

- Como gestor, quero cadastrar e atualizar equipamentos para identificá-los na academia.
- Como gestor, quero excluir equipamentos sem histórico ou inativá-los quando permitido para manter o cadastro correto.

**Acompanhar e inspecionar** — F010

- Como gestor, quero acompanhar situação e localização para conhecer as condições de uso.
- Como gestor, quero registrar inspeções e consultar prazos para acompanhar a segurança.

**Tratar problemas** — F011

- Como gestor, quero registrar problemas e riscos para que o equipamento seja acompanhado.
- Como gestor, quero resolver ou cancelar problemas para registrar o desfecho.

**Gerenciar manutenção** — F012

- Como gestor, quero abrir e acompanhar ordens para organizar a manutenção.
- Como gestor, quero concluir a ordem com o serviço realizado para registrar o atendimento.

### Organizar aulas e desafios

**Perfil:** Gestor, professor e aluno

**Organizar aulas** — F013

- Como gestor, quero organizar a grade de aulas para disponibilizar atividades.

**Inscrever-se em aula** — F013

- Como aluno, quero consultar a grade e me inscrever para participar de aulas.

**Criar desafios** — F014

- Como gestor, quero criar desafios com metas para incentivar a participação.

**Acompanhar desafios** — F014

- Como aluno, quero participar de desafios e acompanhar minha evolução para manter minha motivação.
- Como professor, quero registrar a avaliação física do participante para acompanhar sua evolução no desafio.

### Analisar resultados e receber recomendações

**Perfil:** Gestor, professor e aluno

**Gerar relatórios** — F015

- Como gestor, quero gerar relatórios por período para acompanhar os resultados da academia.

**Comparar e exportar** — F015

- Como gestor, quero comparar e exportar relatórios para analisar e compartilhar os resultados.

**Receber recomendações** — F016

- Como aluno, quero receber sugestões adequadas ao meu perfil para apoiar meu treino.

**Analisar sugestões** — F016

- Como professor, quero analisar sugestões que alteram o treino para orientar o aluno.
