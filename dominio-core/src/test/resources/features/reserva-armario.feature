# language: pt
Funcionalidade: Reservar e liberar armário
  Como aluno da academia
  Quero reservar um armário do vestiário para o horário do meu treino
  Para guardar meus pertences com segurança e liberar o armário quando terminar

  Contexto:
    Dado que hoje é 04/11/2026 e são 09:00
    E que o vestiário tem os armários "A-01" e "A-02"
    E que "mariana" e "rafael" são alunos da academia

  @RN003 @RN004
  Cenário: Reserva confirmada para um horário livre
    Quando "mariana" reserva o armário "A-01" em 04/11/2026 às 10:00 por 3 horas
    Então a reserva de "mariana" é confirmada para o armário "A-01" das 10:00 às 13:00
    E a reserva de "mariana" está "ativa"

  @RN003
  Esquema do Cenário: Horário ou duração fora do funcionamento do vestiário
    Quando "mariana" reserva o armário "A-01" em 05/11/2026 às <inicio> por <duracao> horas
    Então a reserva é recusada com a mensagem "<mensagem>"

    Exemplos:
      | inicio | duracao | mensagem                                 |
      | 05:00  | 1       | O início deve estar entre 06h e 21h      |
      | 22:00  | 1       | O início deve estar entre 06h e 21h      |
      | 21:00  | 2       | A reserva deve terminar até as 22h       |
      | 12:00  | 4       | A duração deve ser de uma a três horas   |
      | 12:00  | 0       | A duração deve ser de uma a três horas   |

  @RN003
  Cenário: Horário que já passou
    Quando "mariana" reserva o armário "A-01" em 04/11/2026 às 08:00 por 1 horas
    Então a reserva é recusada com a mensagem "O horário selecionado já passou"

  @RN001
  Cenário: Armário já reservado no mesmo intervalo
    Dado que "rafael" reservou o armário "A-01" em 04/11/2026 às 10:00 por 2 horas
    Quando "mariana" reserva o armário "A-01" em 04/11/2026 às 11:00 por 1 horas
    Então a reserva é recusada com a mensagem "Este horário não está mais disponível. Escolha outro período"

  @RN001
  Cenário: Intervalo seguinte ao de outro aluno continua livre
    Dado que "rafael" reservou o armário "A-01" em 04/11/2026 às 10:00 por 2 horas
    Quando "mariana" reserva o armário "A-01" em 04/11/2026 às 12:00 por 1 horas
    Então a reserva de "mariana" é confirmada para o armário "A-01" das 12:00 às 13:00

  @RN002
  Cenário: Aluno com reserva agendada não reserva outro armário
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 18:00 por 1 horas
    Quando "mariana" reserva o armário "A-02" em 04/11/2026 às 10:00 por 1 horas
    Então a reserva é recusada com a mensagem "Você já possui uma reserva em uso ou agendada"

  @RN004
  Cenário: Reserva vence no horário de término e libera o armário
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 10:00 por 3 horas
    Quando o horário atual passa a ser 04/11/2026 às 13:00
    E "rafael" reserva o armário "A-01" em 04/11/2026 às 13:00 por 1 horas
    Então a reserva de "mariana" está "vencida" com encerramento às 13:00
    E a reserva de "rafael" é confirmada para o armário "A-01" das 13:00 às 14:00

  @RN004
  Cenário: Vencimento respeita o término mesmo se for processado depois
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 10:00 por 3 horas
    Quando o horário atual passa a ser 06/11/2026 às 18:00
    E as reservas vencidas são processadas
    Então a reserva de "mariana" está "vencida" com encerramento às 13:00

  @RN005
  Cenário: Aluno cancela a reserva antes do início
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 18:00 por 1 horas
    Quando "mariana" cancela a sua reserva
    Então a reserva de "mariana" está "cancelada" com encerramento às 09:00
    E o armário "A-01" volta a ficar disponível

  @RN005
  Cenário: Aluno encerra o uso antes do término
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 10:00 por 3 horas
    Quando o horário atual passa a ser 04/11/2026 às 11:30
    E "mariana" encerra o uso do armário
    Então a reserva de "mariana" está "encerrada" com encerramento às 11:30
    E o armário "A-01" volta a ficar disponível

  @RN005
  Cenário: Uso não pode ser encerrado antes de começar
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 18:00 por 1 horas
    Quando "mariana" encerra o uso do armário
    Então a reserva é recusada com a mensagem "O uso do armário ainda não começou; você pode cancelar a reserva"
    E a reserva de "mariana" está "ativa"

  @RN005
  Esquema do Cenário: Somente o aluno responsável finaliza a reserva
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 09:00 por 2 horas
    Quando "rafael" tenta <acao> a reserva de "mariana"
    Então a reserva é recusada com a mensagem "Esta reserva pertence a outro aluno"
    E a reserva de "mariana" está "ativa"

    Exemplos:
      | acao     |
      | cancelar |
      | encerrar |

  @RN005
  Cenário: Reserva já finalizada não aceita outra finalização
    Dado que "mariana" reservou o armário "A-01" em 04/11/2026 às 09:00 por 2 horas
    E que "mariana" cancelou a sua reserva
    Quando "mariana" encerra o uso do armário
    Então a reserva é recusada com a mensagem "A reserva já foi finalizada"
    E a reserva de "mariana" está "cancelada" com encerramento às 09:00
