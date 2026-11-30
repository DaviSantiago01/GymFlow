# Padrões de projeto

O trabalho pede o uso de padrões de projeto. Combinamos com o professor que cada integrante aplicaria um padrão dentro das suas próprias funcionalidades. Somos sete e a lista tem seis padrões, então o Strategy aparece duas vezes, em funcionalidades diferentes.

| Integrante | Padrão | Onde | Funcionalidade |
| --- | --- | --- | --- |
| Davi Santiago | Template Method | Mudança automática da situação do equipamento | F011 e F012 |
| João Pedro Rodrigues | Decorator | Cálculo do valor devido da mensalidade | F007 |
| Pedro Martins | Proxy | Histórico de alterações do aluno | F005 |
| Lucas Rodrigues | Observer | Cancelamento de aula pela academia | F013 |
| Arthur Queiroz | Iterator | Histórico de avaliações físicas | F004 (avaliação física) |
| Ivan Rocha | Strategy | Montagem de cada tipo de relatório | F015 |
| Raul Ferraz | Strategy | Finalização da reserva de armário | F001 |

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

## Raul: Strategy

**Problema.** A reserva de armário termina de duas formas: o aluno cancela antes de usar ou libera o armário depois de usar. O serviço distinguia os casos por um parâmetro `boolean cancelamento`.

**Solução.** [`FinalizacaoReserva`](../dominio-core/src/main/java/br/edu/cesar/treinoconecta/treinoconectacore/dominio/core/reserva/FinalizacaoReserva.java) é a estratégia, com as implementações `CANCELAMENTO` e `LIBERACAO`. O `ReservaArmarioServico` mantém um único roteiro (bloquear, finalizar e gravar) e recebe a estratégia no lugar do booleano.

**Teste:** `reserva/FinalizacaoReservaTest`.
