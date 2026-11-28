# language: pt
Funcionalidade: Avaliar o professor de um treino concluído
  Como aluno da academia
  Quero avaliar o professor que conduziu um treino que concluí
  Para que a academia e os outros alunos conheçam a qualidade do atendimento

  As notas seguem sempre a ordem dos critérios: auxílio nos exercícios, pontualidade,
  postura profissional e respeito, didática e comunicação e adequação da dificuldade.

  Contexto:
    Dado que hoje é 05/11/2026 e são 09:00
    E que "mariana" e "rafael" treinam na academia
    E que "mariana" concluiu o treino "Hipertrofia A" com o professor "Carlos Lima" em 04/11/2026 das 17:00 às 18:00

  @RN001 @RN002
  Cenário: Avaliação registrada com notas e comentário
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 5, 4, 5, 5 e 4 e o comentário "Corrigiu minha postura no agachamento."
    Então a avaliação de "mariana" para o professor "Carlos Lima" fica registrada com média 4,6
    E a avaliação de "mariana" guarda o comentário "Corrigiu minha postura no agachamento."

  @RN001
  Cenário: Nota zero é válida
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 0, 1, 2, 3 e 5
    Então a avaliação de "mariana" para o professor "Carlos Lima" fica registrada com média 2,2

  @RN001
  Esquema do Cenário: Nota fora da escala de 0 a 5
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas <notas>
    Então a avaliação é recusada com a mensagem "Todas as cinco notas devem ser inteiras entre 0 e 5"

    Exemplos:
      | notas            |
      | -1, 3, 3, 3 e 3  |
      | 3, 3, 6, 3 e 3   |
      | 3, 3, 3, 3 e 10  |

  @RN002
  Cenário: Comentário maior que 500 caracteres
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 4, 4, 4, 4 e 4 e um comentário de 501 caracteres
    Então a avaliação é recusada com a mensagem "O comentário deve ter até 500 caracteres"

  @RN002
  Cenário: Comentário só com espaços não é guardado
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 4, 4, 4, 4 e 4 e o comentário "   "
    Então a avaliação de "mariana" fica sem comentário

  @RN003
  Cenário: Um treino recebe uma única avaliação
    Dado que "mariana" avaliou o treino "Hipertrofia A" com as notas 5, 5, 5, 5 e 5
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 3, 3, 3, 3 e 3
    Então a avaliação é recusada com a mensagem "Você já avaliou este treino. Uma avaliação excluída não pode ser recriada"

  @RN003
  Cenário: Avaliação excluída não pode ser refeita para o mesmo treino
    Dado que "mariana" avaliou o treino "Hipertrofia A" com as notas 5, 5, 5, 5 e 5
    E que "mariana" excluiu a sua avaliação
    Quando "mariana" avalia o treino "Hipertrofia A" com as notas 3, 3, 3, 3 e 3
    Então a avaliação é recusada com a mensagem "Você já avaliou este treino. Uma avaliação excluída não pode ser recriada"

  @RN004
  Cenário: Treino ainda não concluído
    Dado que "mariana" tem o treino "Funcional B" com o professor "Carlos Lima" agendado para 06/11/2026 das 08:00 às 09:00
    Quando "mariana" avalia o treino "Funcional B" com as notas 4, 4, 4, 4 e 4
    Então a avaliação é recusada com a mensagem "Somente treinos concluídos podem ser avaliados"

  @RN004
  Cenário: Aluno não avalia treino de outra pessoa
    Quando "rafael" avalia o treino "Hipertrofia A" com as notas 1, 1, 1, 1 e 1
    Então a avaliação é recusada com a mensagem "Este treino não pertence ao aluno autenticado"

  @RN004 @RN005
  Cenário: Autor altera a avaliação e a data de criação é mantida
    Dado que "mariana" avaliou o treino "Hipertrofia A" com as notas 3, 3, 3, 3 e 3
    Quando o horário atual passa a ser 06/11/2026 às 10:00
    E "mariana" altera a sua avaliação para as notas 5, 5, 5, 5 e 4
    Então a avaliação de "mariana" para o professor "Carlos Lima" fica registrada com média 4,8
    E a avaliação de "mariana" continua criada em 05/11/2026 às 09:00 e foi atualizada em 06/11/2026 às 10:00

  @RN004
  Esquema do Cenário: Somente o autor altera ou exclui a avaliação
    Dado que "mariana" avaliou o treino "Hipertrofia A" com as notas 4, 4, 4, 4 e 4
    Quando "rafael" tenta <acao> a avaliação de "mariana"
    Então a avaliação é recusada com a mensagem "Somente o autor pode acessar ou modificar esta avaliação"
    E a avaliação de "mariana" para o professor "Carlos Lima" fica registrada com média 4,0

    Exemplos:
      | acao    |
      | alterar |
      | excluir |

  @RN005
  Cenário: Autor exclui a avaliação
    Dado que "mariana" avaliou o treino "Hipertrofia A" com as notas 4, 4, 4, 4 e 4
    Quando "mariana" exclui a sua avaliação
    Então o professor "Carlos Lima" fica sem avaliações
