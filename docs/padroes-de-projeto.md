# Padrões de projeto

O trabalho pede o uso de padrões de projeto. Combinamos com o professor que cada integrante aplicaria um padrão dentro das suas próprias funcionalidades. Somos sete e a lista tem seis padrões. O Raul é o integrante a mais e, por isso, pôde escolher um padrão fora da lista: o State, aplicado às suas três funcionalidades.

| Integrante | Padrão | Onde | Funcionalidade |
| --- | --- | --- | --- |
| Davi Santiago | Template Method | Mudança automática da situação do equipamento | F011 e F012 |
| João Pedro Rodrigues | Decorator | Cálculo do valor devido da mensalidade | F007 |
| Pedro Martins | Proxy | Histórico de alterações do aluno | F005 |
| Lucas Rodrigues | Observer | Cancelamento de aula pela academia | F013 |
| Arthur Queiroz | Iterator | Histórico de avaliações físicas | F004 (avaliação física) |
| Ivan Rocha | Strategy | Montagem de cada tipo de relatório | F015 |
| Raul Ferraz | State | Situação da reserva, da avaliação do treino e dos convites do grupo | F001, F017 e F018 |

Além desses, o projeto já publica eventos de domínio (`IEventoDominioPublicador`) na conta de aluno, na reserva de armário, na avaliação do professor e nos grupos de treino. Também é uma forma de Observer: o serviço publica o evento e o Spring entrega aos ouvintes (`@EventListener`), que hoje só registram o evento no log. O Observer do Lucas é diferente: os ouvintes ficam no próprio domínio e reagem ao cancelamento da aula.

Todo o código citado fica em `dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core`, e cada padrão tem um teste próprio na pasta equivalente de `src/test`.

## Davi: Template Method

**Problema.** Duas operações mudam a situação do equipamento sozinhas: um problema grave interdita o aparelho, e o início de uma ordem de manutenção o coloca em manutenção. Os dois serviços repetiam o mesmo roteiro: conferir se a mudança se aplica, evitar registro duplicado e gravar no histórico com um motivo.

**Solução.** A classe abstrata [`MudancaAutomaticaSituacao`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/equipamento/MudancaAutomaticaSituacao.java) tem o método-modelo `aplicar`, que é `final`, e deixa três passos para as subclasses: `situacaoDestino()`, `motivo()` e o gancho opcional `deveAplicar()`.

- [`InterdicaoPorProblema`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/problemaequipamento/InterdicaoPorProblema.java) só interdita quando o problema tem risco ou gravidade crítica.
- [`InicioDeManutencao`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/ordemmanutencao/InicioDeManutencao.java) coloca o equipamento em manutenção.

**Teste:** `equipamento/MudancaAutomaticaSituacaoTest`.

## João Pedro: Decorator

**Problema.** O valor a pagar de uma mensalidade é o valor do plano mais a multa e os juros quando há atraso. Essas contas ficavam todas dentro de `Mensalidade`, e qualquer regra nova (um desconto, por exemplo) exigiria mexer nela.

**Solução.** [`CalculoCobranca`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/mensalidade/CalculoCobranca.java) é o componente. `ValorDoPlano` é o componente concreto, `AcrescimoPorAtraso` é o decorador base, e `MultaPorAtraso` e `JurosPorAtraso` são os decoradores concretos. A mensalidade empilha os decoradores em `calculoDeCobranca(data)` só quando está atrasada. Os valores calculados continuam os mesmos de antes.

**Teste:** `mensalidade/CalculoCobrancaTest`.

## Pedro: Proxy

**Problema.** O histórico de alterações do aluno é gravado numa tabela com descrição de até 250 caracteres. O bloqueio grava `"Bloqueio: " + motivo`, e o motivo pode ter os mesmos 250 caracteres. Com um motivo longo, a gravação falhava no banco e a operação inteira era desfeita.

**Solução.** [`HistoricoAlunoProtegido`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/aluno/HistoricoAlunoProtegido.java) é um proxy de proteção. Ele implementa a mesma interface `IHistoricoAlunoRepositorio` do repositório real e fica na frente dele. Antes de repassar o registro, confere se descrição e responsável estão preenchidos e encurta o que não cabe nas colunas. O `AlunoServico` passa a falar com o histórico sempre pelo proxy.

**Teste:** `aluno/HistoricoAlunoProtegidoTest`.

## Lucas: Observer

**Problema.** Quando a academia cancela uma aula, as inscrições precisam ser canceladas também. Essa chamada estava fixa no meio do serviço, e qualquer outra reação ao cancelamento, como um aviso aos alunos, teria que ser enfiada ali.

**Solução.** O [`AulaServico`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/aula/AulaServico.java) virou o sujeito: mantém uma lista de [`OuvinteAula`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/aula/OuvinteAula.java), com `adicionarOuvinte` e `removerOuvinte`, e avisa todos depois de gravar o cancelamento. O ouvinte padrão, `CancelamentoDasInscricoes`, faz o que o sistema já fazia.

**Teste:** `aula/OuvinteAulaTest`.

## Arthur: Iterator

**Problema.** O `HistoricoDeAvaliacao` tinha vários laços com índice, alguns de trás para a frente e outros filtrando as avaliações que mediram um indicador. Cada regra repetia a forma de andar pela lista.

**Solução.** O histórico passou a ser `Iterable<AvaliacaoFisica>` e oferece três percursos: `iterator()` (cronológico), `doMaisRecente()` e `comValorDe(indicador)`. Quem anda pela lista é o iterador concreto [`PercursoDeAvaliacoes`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/avaliacaofisica/PercursoDeAvaliacoes.java). As regras de comparação e evolução agora usam esses percursos.

**Teste:** `avaliacaofisica/PercursoDeAvaliacoesTest`.

## Ivan: Strategy

**Problema.** O `GeradorConteudo` decidia o que entra em cada relatório com um `switch` de oito casos. Para criar um relatório novo era preciso mexer nesse bloco.

**Solução.** [`MontagemRelatorio`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/relatorio/MontagemRelatorio.java) é a estratégia, com uma implementação por tipo de relatório: `DesempenhoGeral`, `MatriculasEvasao`, `FrequenciaOcupacao`, `ReceitaInadimplencia`, `DesempenhoPersonais`, `RiscoEvasao` e `MetasAcademia`. O gerador virou o contexto: escolhe a estratégia pelo tipo e entrega a ela um `SecoesRelatorio`, onde a estratégia preenche as seções.

**Teste:** `relatorio/MontagemRelatorioTest`, além dos cenários de `relatorios.feature`, que continuam passando.

## Raul: State

**Problema.** As três funcionalidades do Raul giram em torno de algo que muda de situação, e cada situação aceita operações diferentes:

- F001: a reserva de armário ativa pode ser cancelada, liberada ou vencer; depois de finalizada, não aceita mais nada.
- F017: o treino só pode ser avaliado depois de concluído, e uma única vez.
- F018: o convite pendente pode ser respondido até o prazo e expira nele; só a presença confirmada ocupa vaga e pode ser cancelada.

Essas regras ficavam espalhadas em comparações com a situação (`situacao == ATIVA`, `situacao != PENDENTE`, `situacao == CONFIRMADO`) repetidas em cada operação.

**Solução.** Cada situação virou um estado com o próprio comportamento. Os estados são constantes de `enum` que sobrescrevem os métodos da transição, o que mantém a gravação no banco pelo nome da situação. A entidade é o contexto: confere quem pede a operação e delega o resto à situação atual.

- F001: [`SituacaoReserva`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/reserva/SituacaoReserva.java). `ATIVA` cancela, encerra e vence; `CANCELADA`, `ENCERRADA` e `VENCIDA` são finais. O contexto é `ReservaArmario`.
- F017: [`SituacaoAvaliacaoTreino`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/avaliacaoprofessor/SituacaoAvaliacaoTreino.java). `AGUARDANDO_CONCLUSAO` e `AVALIADO` recusam a avaliação; `AVALIAVEL` cria. O contexto é `AvaliacaoProfessorServico`, que descobre a situação do treino com `SituacaoAvaliacaoTreino.de(...)`.
- F018: [`SituacaoConviteGrupo`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/grupotreino/SituacaoConviteGrupo.java) e [`SituacaoConviteTreino`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/grupotreino/SituacaoConviteTreino.java). Os contextos são `ConviteGrupo` e `ConviteTreino`.

As mensagens de erro e o comportamento continuam os mesmos de antes.

A F001 também mantém a estratégia [`FinalizacaoReserva`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/reserva/FinalizacaoReserva.java) (`CANCELAMENTO` e `LIBERACAO`), feita antes. Os dois padrões se completam: a estratégia escolhe qual transição o serviço pede, e o estado decide se a reserva aceita essa transição.

**Testes:** `reserva/SituacaoReservaTest`, `avaliacaoprofessor/SituacaoAvaliacaoTreinoTest` e `grupotreino/SituacaoConviteTest`, além dos cenários BDD de `reserva-armario.feature`, `avaliacao-professor.feature` e `grupos-treino.feature`, que continuam passando.
