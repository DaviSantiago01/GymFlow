# Mapa de histórias do GymFlow

O mapa segue a jornada do aluno da esquerda para a direita e termina nas atividades do gestor. Cada atividade do backbone tem as tarefas do usuário logo abaixo, e as histórias estão separadas por release. As regras citadas nos critérios de aceitação estão numeradas em [dominio.md](dominio.md).

## Backbone e tarefas

| Atividade | Tarefas |
| --- | --- |
| A1. Entrar na academia | Criar conta; entrar no sistema; aderir a um plano; pagar mensalidades |
| A2. Usar o vestiário | Ver armários livres; reservar armário; acompanhar a reserva; liberar armário; consultar histórico |
| A3. Treinar | Consultar o plano de treino; registrar a execução; ver a evolução das cargas |
| A4. Avaliar o atendimento | Ver treinos concluídos; avaliar o professor; rever, alterar ou excluir a avaliação; consultar o perfil do professor |
| A5. Treinar em grupo | Criar grupo e convidar colegas; responder convite; propor treino com professor; confirmar ou cancelar presença; sair ou encerrar o grupo |
| A6. Acompanhar a evolução | Registrar avaliação física; definir metas; participar de desafios; receber recomendações |
| A7. Gerir a academia | Cadastrar alunos; controlar a entrada; gerenciar planos e mensalidades; gerenciar profissionais; cuidar dos equipamentos; agendar aulas; gerar relatórios |

## Releases

| Release | Objetivo | Histórias |
| --- | --- | --- |
| MVP | O aluno usa a academia pelo sistema: cria a conta, garante o armário, avalia o professor e treina com colegas. | H01, H02, H03, H04 |
| Release 2 | Treino e evolução acompanhados pelo professor, com a parte financeira básica. | H05, H06, H07, H08, H09, H10 |
| Release 3 | Gestão completa da unidade e uso dos dados para decidir. | H11 a H17 |

## MVP

### H01. Criar conta de aluno (A1)

Como **visitante**, quero **criar minha conta de aluno com nome, usuário e senha**, para **usar os serviços da academia pelo sistema**.

Critérios de aceitação:
1. Com nome, usuário e senha válidos e confirmação igual à senha, a conta é criada e o aluno já consegue entrar (RN01).
2. O usuário é guardado em minúsculas e sem espaços nas pontas; usuário fora do padrão é recusado (RN01).
3. Usuário já usado por outro aluno é recusado com a mensagem "Este nome de usuário já está em uso" (RN02).
4. Senha com menos de 8 caracteres ou confirmação diferente impede a criação, e nada é gravado (RN01).
5. A nova conta tem só o papel de aluno (RN03).

Cenários: [conta-aluno.feature](../dominio-core/src/test/resources/features/conta-aluno.feature). Tela: `/cadastro`.

### H02. Reservar e liberar armário (A2)

Como **aluno**, quero **reservar um armário do vestiário para o horário do meu treino e liberá-lo quando terminar**, para **guardar meus pertences sem disputar armário com outros alunos**.

Critérios de aceitação:
1. O aluno escolhe armário, data, hora cheia de início e duração de uma a três horas entre 06h e 22h; horários no passado são recusados (RN06).
2. Um armário não aceita reservas sobrepostas, mas o intervalo seguinte continua disponível (RN04).
3. Quem já tem reserva em uso ou agendada não reserva outro armário (RN05).
4. No horário de término a reserva vence e o armário fica livre, com o encerramento igual ao término (RN07).
5. O responsável cancela antes do início ou encerra o uso depois do início; outro aluno não consegue, e reserva finalizada não muda mais (RN08).

Cenários: [reserva-armario.feature](../dominio-core/src/test/resources/features/reserva-armario.feature). Telas: `/core/armario/pesquisa`, `/core/armario/:id/visualizacao`, `/core/reserva-armario/:id/confirmacao`, `/core/reserva-armario/acompanhamento` e `/core/reserva-armario/pesquisa` (histórico).

### H03. Avaliar o professor de um treino concluído (A4)

Como **aluno**, quero **dar notas ao professor que conduziu um treino que concluí**, para **que a academia e os colegas conheçam a qualidade do atendimento**.

Critérios de aceitação:
1. A avaliação exige as cinco notas inteiras de 0 a 5; o comentário é opcional e tem até 500 caracteres (RN09, RN10).
2. Cada treino recebe uma única avaliação, e a avaliação excluída não pode ser refeita (RN11).
3. Só o aluno do treino avalia, e só depois que o treino terminou (RN12).
4. Só o autor altera ou exclui a avaliação; a data de criação é mantida na alteração (RN12).
5. O perfil do professor mostra a média geral, as médias por critério e as dez avaliações mais recentes, ou "Sem avaliações" (RN13).

Cenários: [avaliacao-professor.feature](../dominio-core/src/test/resources/features/avaliacao-professor.feature). Telas: `/core/treino/pesquisa`, `/core/treino/:id/avaliacao`, `/core/avaliacao-professor/:id/visualizacao`, `/core/avaliacao-professor/:id/edicao`, `/core/professor/pesquisa` e `/core/professor/:id/visualizacao`.

### H04. Treinar em grupo (A5)

Como **aluno**, quero **organizar um grupo com colegas e propor treinos com um professor**, para **treinar acompanhado e saber com antecedência quem vai comparecer**.

Critérios de aceitação:
1. O aluno cria o grupo com nome de até 60 caracteres, vira organizador e já participa (RN14, RN15).
2. O organizador convida só alunos da mesma academia, sem convites repetidos; o convidado aceita ou recusa o próprio convite (RN16).
3. O treino é proposto em hora cheia, com mais de uma hora de antecedência e com um professor livre e dentro da jornada; todos os membros recebem convite e o organizador já fica confirmado (RN17, RN18).
4. O membro confirma a presença até o prazo, uma hora antes do início; depois disso os pendentes expiram (RN19, RN20).
5. A presença pode ser cancelada até uma hora antes; quem tem presença confirmada não sai do grupo; o organizador encerra o grupo e os treinos futuros são cancelados (RN21, RN22).

Cenários: [grupos-treino.feature](../dominio-core/src/test/resources/features/grupos-treino.feature). Telas: `/core/grupo-treino/pesquisa`, `/core/grupo-treino/criacao`, `/core/grupo-treino/:id/visualizacao`, `/core/grupo-treino/:id/agenda`, `/core/grupo-treino/convites-treino` e `/core/grupo-treino/:id/treinos/:treino/visualizacao`.

## Release 2

### H05. Prescrever plano de treino (A3)

Como **professor**, quero **montar e revisar o plano de treino do aluno com exercícios, séries, repetições, carga e intervalo**, para **orientar a rotina dele na academia**.

Critérios de aceitação:
1. O plano só é ativado com pelo menos uma divisão, cada divisão com exercícios, sem exercício repetido na mesma divisão e com frequência igual aos dias cadastrados.
2. Séries, repetições, carga e intervalo respeitam os limites da academia e a faixa do objetivo do aluno.
3. O aluno tem um único plano ativo; o novo plano substitui o anterior, que continua consultável.
4. Só o personal responsável altera ou encerra o plano, e cada alteração cria uma nova versão.

Cenários: `plano-de-treino.feature`.

### H06. Registrar a execução dos exercícios (A3)

Como **aluno**, quero **registrar as cargas e repetições que fiz em cada exercício**, para **acompanhar minha evolução e receber sugestão de progressão**.

Critérios de aceitação:
1. A execução só é aceita no plano ativo do próprio aluno, para exercício da divisão do dia.
2. Cada execução guarda data, exercício, séries, repetições e carga, sem sobrescrever as anteriores, e respeita os limites do plano.
3. Execuções consecutivas no limite superior geram sugestão de progressão de carga.

Cenários: `execucao-de-exercicio.feature`.

### H07. Registrar avaliação física (A6)

Como **professor**, quero **registrar peso, altura e medidas do aluno**, para **comparar avaliações e identificar a evolução**.

Critérios de aceitação:
1. Peso, altura e medidas respeitam os limites da academia, e a data não pode ser futura nem anterior à última avaliação.
2. O IMC é calculado e classificado pelas faixas da academia.
3. Cada avaliação é comparada com a anterior, com diferença absoluta, percentual e tendência.
4. Correções criam nova versão e preservam os dados anteriores.

Cenários: `avaliacao-fisica.feature`.

### H08. Definir metas de evolução (A6)

Como **professor**, quero **definir metas com prazo para o aluno**, para **orientar o treino e avaliar se o objetivo foi cumprido**.

Critérios de aceitação:
1. A meta tem indicador já avaliado, valor desejado positivo e diferente do atual e período ainda não encerrado.
2. Não há duas metas ativas no mesmo período.
3. O cumprimento é calculado a partir das avaliações físicas, e a meta atingida registra a data.

Cenários: `meta.feature`.

### H09. Gerenciar planos e mensalidades (A1, A7)

Como **gestor**, quero **cadastrar planos, vincular alunos e controlar as mensalidades**, para **manter a cobrança da academia em dia**.

Critérios de aceitação:
1. O plano tem nome, valor positivo e duração válida, sem repetir nome e duração de outro plano ativo.
2. O aluno tem uma única adesão ativa, que gera as mensalidades de cada período sem duplicar.
3. Mensalidade vencida fica atrasada com multa e juros; o pagamento quita e o estorno reabre, sempre com histórico.
4. Troca e cancelamento preservam a adesão anterior e as mensalidades.

Cenários: `planos-mensalidades.feature` e `recorrencia-planos.feature`.

### H10. Gerenciar profissionais (A7)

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
| H11. Cuidar dos equipamentos (A7) | Como gestor, quero registrar equipamentos, inspeções, problemas e ordens de manutenção, para manter os aparelhos seguros. | Inspeção reprovada ou problema crítico interditam o equipamento; ordem concluída resolve o problema; equipamento com histórico não é excluído, só inativado. | `equipamento.feature`, `registro-equipamento.feature`, `problema-equipamento.feature`, `ordem-manutencao.feature` |
| H12. Agendar aulas (A7) | Como gestor, quero montar a grade de aulas coletivas, para que os alunos se inscrevam. | Professor sem choque de horário; limite de vagas respeitado. | `aula.feature` |
| H13. Participar de desafios (A6) | Como aluno, quero me inscrever em desafios com metas, para me manter motivado. | Vigência mínima de sete dias; inscrição até cinco dias após o início; avaliação trancada depois de 48 horas. | `desafio.feature` |
| H14. Gerar relatórios (A7) | Como gestor, quero relatórios de matrículas, frequência e receita por período, para tomar decisões. | Valores congelados na geração; comparação com o período anterior; dados pessoais mascarados. | `relatorios.feature` |
| H15. Receber recomendações (A6) | Como aluno, quero sugestões de treino, horário e aula de acordo com meu perfil, para treinar melhor. | Ajustes de treino passam pelo professor; o aluno aceita ou recusa. | `recomendacoes.feature` |
| H16. Cadastrar alunos pela administração (A7) | Como gestor, quero cadastrar, bloquear e reativar alunos, para manter o cadastro correto. | CPF e e-mail únicos; menor de idade exige responsável; alterações ficam no histórico. | especificado em F005 |
| H17. Controlar a entrada (A7) | Como gestor, quero registrar entradas e saídas, para acompanhar a frequência. | Aluno bloqueado ou sem matrícula ativa não entra; tempo de permanência calculado. | especificado em F006 |

## Diagrama

```mermaid
flowchart TB
    subgraph backbone[Backbone]
        direction LR
        A1[A1. Entrar na academia] --- A2[A2. Usar o vestiário] --- A3[A3. Treinar] --- A4[A4. Avaliar o atendimento] --- A5[A5. Treinar em grupo] --- A6[A6. Acompanhar a evolução] --- A7[A7. Gerir a academia]
    end

    subgraph mvp[MVP]
        direction LR
        H01[H01. Criar conta de aluno]
        H02[H02. Reservar e liberar armário]
        H03[H03. Avaliar o professor]
        H04[H04. Treinar em grupo]
    end

    subgraph r2[Release 2]
        direction LR
        H09[H09. Planos e mensalidades]
        H05[H05. Prescrever plano de treino]
        H06[H06. Registrar execução]
        H07[H07. Avaliação física]
        H08[H08. Metas]
        H10[H10. Profissionais]
    end

    subgraph r3[Release 3]
        direction LR
        H13[H13. Desafios]
        H15[H15. Recomendações]
        H11[H11. Equipamentos]
        H12[H12. Aulas]
        H14[H14. Relatórios]
        H16[H16. Cadastro administrativo]
        H17[H17. Controle de entrada]
    end

    A1 --> H01
    A2 --> H02
    A4 --> H03
    A5 --> H04
    A1 --> H09
    A3 --> H05
    A3 --> H06
    A6 --> H07
    A6 --> H08
    A7 --> H10
    A6 --> H13
    A6 --> H15
    A7 --> H11
    A7 --> H12
    A7 --> H14
    A7 --> H16
    A7 --> H17

    classDef atividade fill:#1f2933,stroke:#9be22d,color:#ffffff
    classDef historiaMvp fill:#9be22d,stroke:#4d7a00,color:#111111
    classDef historiaR2 fill:#dbeafe,stroke:#1d4ed8,color:#111111
    classDef historiaR3 fill:#f3f4f6,stroke:#6b7280,color:#111111
    class A1,A2,A3,A4,A5,A6,A7 atividade
    class H01,H02,H03,H04 historiaMvp
    class H05,H06,H07,H08,H09,H10 historiaR2
    class H11,H12,H13,H14,H15,H16,H17 historiaR3
```
