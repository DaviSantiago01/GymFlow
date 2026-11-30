# Domínio do GymFlow

## Visão geral

Uma academia de bairro costuma controlar a rotina dos alunos com planilhas, fichas de papel e grupos de mensagem. O aluno não sabe se vai encontrar armário livre no vestiário, não tem onde registrar o que achou do atendimento do professor e combina treinos com os colegas sem saber quem realmente vai aparecer. O professor perde o histórico de cargas e de avaliações físicas, e o gestor só descobre um equipamento quebrado quando alguém reclama.

O GymFlow organiza essa rotina em um único sistema. O aluno cria sua conta, reserva armários, consulta e registra seus treinos, avalia o professor depois de cada treino concluído e monta grupos para treinar junto. O professor prescreve planos de treino e acompanha a evolução dos alunos. O gestor cuida de planos, mensalidades, profissionais, equipamentos e relatórios da unidade.

O núcleo do negócio está em dois subdomínios: **Treinamento** (o que o aluno treina e como evolui) e **Comunidade** (a relação entre alunos e professores). Os demais apoiam esse núcleo: **Matrícula e financeiro**, **Operação da unidade**, **Equipe** e **Análises** (relatórios e recomendações). **Identidade e acesso** é genérico e foi resolvido com o Spring Security. O domínio e o contexto compartilhado estão em [compartilhado/projeto.cml](compartilhado/projeto.cml), e cada subdomínio tem o seu contexto delimitado em `docs/<subdomínio>/projeto.cml`. As relações entre os contextos seguem os imports entre os pacotes do código: matrícula é a base; equipe depende de matrícula; operação e treinamento dependem das duas; comunidade depende de operação; análises depende de treinamento.

## Atores

| Ator | Papel no sistema (`Autorizacao`) | O que faz |
| --- | --- | --- |
| Visitante | nenhum | Cria a própria conta de aluno. |
| Aluno | `USUARIO` | Reserva armários, consulta o treino, registra a execução, avalia professores, participa de grupos de treino e de desafios. |
| Professor (personal) | `PERSONAL` | Prescreve planos de treino, registra avaliações físicas, define metas e conduz treinos de grupo. |
| Gestor | `ADMINISTRADOR` | Gerencia planos, adesões, mensalidades, profissionais, equipamentos, aulas e relatórios. |
| Rotinas agendadas | sistema | Vencem reservas de armário no horário de término e encerram as confirmações de treinos de grupo no prazo. |

## Regras de negócio

A coluna **Origem** aponta a especificação detalhada em `docs/core/funcionalidades` e a tag usada nos cenários `.feature`.

### Conta de aluno

| Nº | Regra | Origem |
| --- | --- | --- |
| RN01 | O nome tem de 2 a 100 caracteres. O usuário tem de 3 a 40 caracteres (letras, números, ponto, hífen ou sublinhado), começa com letra ou número e é guardado em minúsculas. A senha tem pelo menos 8 caracteres e no máximo 72 bytes e precisa ser confirmada. | F002 RN001 |
| RN02 | Dois alunos não podem ter o mesmo usuário. O aluno e a sua credencial são gravados juntos. | F002 RN002 |
| RN03 | Toda conta criada pelo cadastro público recebe apenas o papel de aluno. | F002 RN003 |

### Reserva de armário

| Nº | Regra | Origem |
| --- | --- | --- |
| RN04 | Um armário não pode ter duas reservas ativas com períodos que se sobrepõem. | F001 RN001 |
| RN05 | Cada aluno pode ter no máximo uma reserva ativa, em uso ou agendada. | F001 RN002 |
| RN06 | A reserva começa em hora cheia, dura de uma a três horas, fica entre 06h e 22h e não pode começar no passado. | F001 RN003 |
| RN07 | Ao chegar o horário de término, a reserva vence sozinha e o encerramento registrado é o próprio término, mesmo que o vencimento seja processado depois. | F001 RN004 |
| RN08 | Só o aluno responsável cancela a reserva ou encerra o uso, e só enquanto ela estiver ativa. Encerrar o uso só é possível depois do início; antes disso o aluno cancela. A reserva finalizada continua no histórico. | F001 RN005 |

### Avaliação do professor

| Nº | Regra | Origem |
| --- | --- | --- |
| RN09 | A avaliação tem cinco notas inteiras de 0 a 5: auxílio nos exercícios, pontualidade, postura profissional e respeito, didática e comunicação e adequação da dificuldade. | F017 RN001 |
| RN10 | O comentário é opcional, tem até 500 caracteres e é guardado sem espaços nas pontas. | F017 RN002 |
| RN11 | Cada treino recebe uma única avaliação. Depois de excluída, a avaliação daquele treino não pode ser refeita. | F017 RN003 |
| RN12 | Só o aluno do treino avalia, e só depois que o treino foi concluído. Só o autor altera ou exclui a avaliação, e a data de criação não muda na alteração. | F017 RN004 |
| RN13 | A média geral do professor considera as cinco notas de todas as avaliações existentes. Professor sem avaliações aparece como "Sem avaliações", nunca com nota zero. | F017 RN005 |

### Grupo de treino

| Nº | Regra | Origem |
| --- | --- | --- |
| RN14 | O nome do grupo é obrigatório, tem até 60 caracteres e é guardado sem espaços nas pontas. | F018 RN01 |
| RN15 | Quem cria o grupo é o organizador e já entra como membro. Só o organizador renomeia, convida, propõe ou cancela treinos e encerra o grupo. | F018 RN02 |
| RN16 | Só alunos da mesma academia podem ser convidados. Quem já participa ou tem convite pendente não recebe outro. Só o convidado aceita ou recusa o próprio convite. | F018 RN03 |
| RN17 | O treino do grupo começa em hora cheia, entre 06h e 21h, com mais de uma hora de antecedência. O prazo de confirmação termina uma hora antes do início. Todos os membros recebem convite e o organizador já fica confirmado. | F018 RN04 e RN09 |
| RN18 | O professor escolhido precisa trabalhar no horário e não pode estar em outro treino de grupo ou aula ao mesmo tempo. Cada horário comporta no máximo dois treinos de grupo. | F018 RN09 e RN10 |
| RN19 | Só o convidado confirma ou recusa a presença, enquanto o convite estiver pendente e o prazo não tiver terminado. | F018 RN05 |
| RN20 | No prazo de confirmação, os convites pendentes expiram e as presenças confirmadas continuam valendo. | F018 RN06 |
| RN21 | A presença confirmada pode ser cancelada até uma hora antes do treino, inclusive no minuto exato. | F018 RN07 |
| RN22 | O membro só sai do grupo se não tiver presença confirmada em treino futuro. O organizador não sai: ele encerra o grupo, o que cancela os treinos futuros e mantém o histórico. | F018 RN08 |

As regras das demais funcionalidades (planos de treino, avaliação física, metas, planos e mensalidades, profissionais, equipamentos, aulas, desafios, relatórios e recomendações) estão nas especificações F003 a F016 em `docs/core/funcionalidades`.

## Glossário

Os termos abaixo são usados com o mesmo nome nas histórias, nos cenários `.feature`, no modelo CML e nas classes do módulo `dominio-core`.

| Termo | Classe | Definição | Exemplo de uso |
| --- | --- | --- | --- |
| Academia | `Academia` | Unidade física onde o aluno treina. Todo aluno pertence a uma academia. | "Só alunos da mesma academia entram no grupo." |
| Aluno | `Aluno` | Pessoa matriculada que usa os serviços da academia. Identificado pelo seu usuário. | "A aluna Mariana reservou o armário A-01." |
| Conta de aluno | `ContaAlunoCriada` (evento) | Aluno com credencial de acesso criada pelo cadastro público. | "Rafael criou a conta rafael.lima." |
| Usuário | `Aluno.usuario` | Nome único usado para entrar no sistema, sempre em minúsculas. | "O usuário mariana.costa já está em uso." |
| CPF | `Cpf` | Documento de alunos, responsáveis legais e profissionais, validado pelos dígitos verificadores. Fica no domínio compartilhado. | "Já existe outro aluno cadastrado com este CPF." |
| Papel | `Autorizacao` | Perfil de acesso: `USUARIO` (aluno), `PERSONAL` (professor) ou `ADMINISTRADOR` (gestor). | "Contas do cadastro público recebem o papel de aluno." |
| Profissional | `Profissional` | Professor ou personal trainer cadastrado pelo gestor, com CPF, CREF e jornada semanal. | "O gestor inativou um profissional." |
| Professor | `Professor` | Profissional que conduz treinos e recebe avaliações dos alunos. | "O perfil do professor mostra a média geral." |
| Disponibilidade do profissional | `DisponibilidadeProfissional` | Faixa de horário em que o profissional trabalha em um dia da semana. | "Carlos trabalha às sextas das 06h às 22h." |
| Armário | `Armario`, `ArmarioCodigo` | Armário do vestiário, identificado por um código como A-01. | "O armário A-02 fica no vestiário principal." |
| Reserva de armário | `ReservaArmario` | Direito de uso de um armário por um aluno durante um período. | "A reserva de Mariana vai das 10h às 13h." |
| Período da reserva | `PeriodoReserva` | Intervalo de uma a três horas, em hora cheia, dentro do horário do vestiário. | "Período de 04/11 das 10h às 13h." |
| Situação da reserva | `SituacaoReserva` | Ativa, cancelada (antes do uso), encerrada (pelo aluno depois do início) ou vencida (no término). | "A reserva ficou vencida às 13h." |
| Treino | `Treino` | Sessão de treino do aluno conduzida por um professor. Depois de concluída, pode ser avaliada. Não é a divisão do plano. | "Mariana concluiu o treino Hipertrofia A." |
| Avaliação do professor | `AvaliacaoProfessor` | Opinião do aluno sobre o professor de um treino concluído, com notas e comentário. | "Mariana avaliou o treino com média 4,6." |
| Notas da avaliação | `NotasAvaliacao` | As cinco notas de 0 a 5 de uma avaliação e a sua média. | "Notas 5, 4, 5, 5 e 4." |
| Critério | campos de `NotasAvaliacao` | Auxílio nos exercícios, pontualidade, postura, didática e adequação da dificuldade. | "Pontualidade recebeu nota 4." |
| Grupo de treino | `GrupoTreino` | Grupo criado por um aluno para treinar com colegas da mesma academia. | "Mariana criou o grupo Treino das Quintas." |
| Nome do grupo | `NomeGrupo` | Nome obrigatório de até 60 caracteres. | "O nome foi salvo como Treino das Quintas." |
| Organizador | `GrupoTreino.organizador` | Aluno que criou e administra o grupo. | "Só o organizador propõe treinos." |
| Participação no grupo | `ParticipacaoGrupo` | Período em que um aluno foi membro do grupo. Continua no histórico depois da saída. | "Rafael participa do grupo desde 06/11." |
| Convite para o grupo | `ConviteGrupo` | Chamado do organizador para um aluno entrar no grupo. Pode ser aceito ou recusado. | "Rafael aceitou o convite." |
| Treino do grupo | `TreinoGrupo` | Encontro do grupo em um horário, com um professor, proposto pelo organizador. | "Treino do grupo na sexta às 18h com Carlos." |
| Horário do treino do grupo | `HorarioTreinoGrupo` | Horário fixo de uma hora, em hora cheia, entre 06h e 21h. | "18h é um horário oferecido; 18h30 não é." |
| Convite para o treino (presença) | `ConviteTreino` | Presença de um membro em um treino do grupo: pendente, confirmada, recusada, expirada ou cancelada. | "A presença de Rafael está confirmada." |
| Prazo de confirmação | `TreinoGrupo.prazo` | Momento, uma hora antes do início, em que as presenças pendentes expiram. | "O prazo do treino das 18h é 17h." |
| Plano de treino | `PlanoDeTreino` | Prescrição do professor para o aluno, com divisões de treino, séries e frequência semanal. | "O professor revisou o plano de Mariana." |
| Divisão de treino | `DivisaoTreino` | Parte do plano feita em um dia da semana, com nome, objetivo e séries (por exemplo, A, B e C). Não se confunde com o treino, que é a sessão com o professor. | "A divisão A, de segunda, é de peito e tríceps." |
| Execução de exercício | `ExecucaoDeExercicio` | Registro feito pelo aluno das cargas e repetições realizadas. | "Mariana registrou 3 séries de supino." |
| Avaliação física | `AvaliacaoFisica` | Medidas corporais, peso e altura registrados pelo professor em uma data. | "A avaliação física de outubro mostrou IMC 23." |
| Meta | `Meta` | Objetivo de evolução do aluno com prazo. | "Meta de reduzir 3 cm de cintura até dezembro." |
| Plano | `Plano` | Plano comercial da academia, com valor e duração. | "Plano trimestral." |
| Adesão ao plano | `AdesaoPlano` | Vínculo do aluno com um plano, que gera as mensalidades. | "A adesão de Mariana ao plano mensal." |
| Mensalidade | `Mensalidade` | Cobrança de um período da adesão. | "A mensalidade de novembro está em atraso." |
| Registro de acesso | `RegistroAcesso` | Entrada e saída do aluno na academia. | "Entrada registrada às 7h12." |
| Equipamento | `Equipamento` | Aparelho da academia acompanhado pelo gestor. | "A esteira 3 está em manutenção." |
| Problema de equipamento | `ProblemaEquipamento` | Defeito relatado em um equipamento. | "Problema grave na polia do cross-over." |
| Ordem de manutenção | `OrdemManutencao` | Serviço aberto para resolver problemas de um equipamento. | "A ordem foi concluída ontem." |
| Aula | `Aula` | Turma coletiva com professor, data, horário e limite de vagas. | "Aula de funcional às 19h." |
| Desafio | `Desafio` | Competição com meta, criada pelo gestor, em que o aluno se inscreve. | "Desafio de 30 dias de corrida." |
| Relatório | `Relatorio` | Resultado de uma análise de período gerada pelo gestor. | "Relatório de frequência de outubro." |
| Recomendação | `Recomendacao` | Sugestão personalizada de treino, horário ou aula para o aluno. | "Recomendação de trocar o leg press." |
| Evento de domínio | `EventoDominio` | Fato do negócio que já aconteceu e que outros contextos podem acompanhar. | "ReservaArmarioConfirmada foi publicado." |
| Reserva confirmada | `ReservaArmarioConfirmada` | Evento publicado quando o aluno reserva um armário. | |
| Reserva finalizada | `ReservaArmarioFinalizada` | Evento publicado quando a reserva é cancelada ou encerrada e o armário volta a ficar livre. | |
| Avaliação registrada | `AvaliacaoProfessorRegistrada` | Evento publicado quando o aluno avalia um treino; alimenta as médias do professor. | |
| Treino do grupo proposto | `TreinoGrupoProposto` | Evento publicado com os convidados e o prazo de confirmação do novo treino. | |
| Grupo encerrado | `GrupoTreinoEncerrado` | Evento publicado quando o organizador encerra o grupo. | |

## Como o domínio aparece no código

- Cada agregado fica em `dominio-core`, no pacote `br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.<agregado>`. As invariantes são verificadas nos construtores e nos métodos do próprio agregado (por exemplo, `ReservaArmario.cancelar` recusa quem não é o responsável).
- Fábricas: métodos estáticos que criam o agregado já válido, como `ReservaArmario.confirmar`, `PeriodoReserva.criar`, `AvaliacaoProfessor.criar`, `GrupoTreino.criar`, `TreinoGrupo.propor` e `Aluno.cadastrar`.
- Serviços de domínio (`*Servico`) coordenam os casos de uso: identificam o aluno autenticado, bloqueiam os agregados envolvidos, consultam os repositórios e publicam os eventos de domínio por meio de `IEventoDominioPublicador`.
- Repositórios são interfaces no pacote `spi` do domínio. As implementações JPA ficam em `infraestrutura`, e os cenários BDD usam versões em memória em `dominio-core/src/test/java/.../memoria`.
