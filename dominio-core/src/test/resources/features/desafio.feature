# language: pt
Funcionalidade: Metas e desafios fitness
  Como aluno, quero participar de desafios com uma meta pessoal,
  para me manter motivado e acompanhar a minha evolução

  Cenário: Aceitar vigência mínima de sete dias
    Quando criar um desafio com início "2026-11-01" e término "2026-11-08"
    Então o desafio é válido

  Cenário: Rejeitar vigência menor que sete dias
    Quando criar um desafio com início "2026-11-01" e término "2026-11-07"
    Então o desafio é rejeitado

  Cenário: Permitir inscrição até cinco dias após o início
    Dado um desafio de "2026-11-01" a "2026-11-15"
    Quando verificar inscrição em "2026-11-06"
    Então a inscrição está aberta

  Cenário: Bloquear inscrição após o quinto dia
    Dado um desafio de "2026-11-01" a "2026-11-15"
    Quando verificar inscrição em "2026-11-07"
    Então a inscrição está encerrada

  Cenário: Trancar avaliação depois de quarenta e oito horas
    Dado avaliação registrada em "2026-11-01T10:00:00-03:00"
    Quando verificar às "2026-11-03T10:00:01-03:00"
    Então a avaliação está bloqueada

  Cenário: Aluno avaliado se inscreve com a sua meta
    Dado que hoje é 03/11/2026 e são 08:00
    E que o gestor criou o desafio "Novembro sem desculpas" de CINTURA de 02/11/2026 a 30/11/2026
    E que a instrutora registrou a avaliação inicial de "mariana" no desafio "Novembro sem desculpas" com cintura de 74.0 cm
    Quando "mariana" se inscreve no desafio "Novembro sem desculpas" com a meta de CINTURA de 71.0
    Então "mariana" participa do desafio "Novembro sem desculpas" com a meta de 71.0

  Cenário: Inscrição exige a avaliação inicial
    Dado que hoje é 03/11/2026 e são 08:00
    E que o gestor criou o desafio "Novembro sem desculpas" de CINTURA de 02/11/2026 a 30/11/2026
    Quando "mariana" se inscreve no desafio "Novembro sem desculpas" com a meta de CINTURA de 71.0
    Então a inscrição no desafio é recusada com a mensagem "Registre a avaliação inicial antes da inscrição."

  Cenário: Meta precisa usar o indicador do desafio
    Dado que hoje é 03/11/2026 e são 08:00
    E que o gestor criou o desafio "Novembro sem desculpas" de CINTURA de 02/11/2026 a 30/11/2026
    E que a instrutora registrou a avaliação inicial de "mariana" no desafio "Novembro sem desculpas" com cintura de 74.0 cm
    Quando "mariana" se inscreve no desafio "Novembro sem desculpas" com a meta de PESO de 65.0
    Então a inscrição no desafio é recusada com a mensagem "O indicador da meta deve corresponder ao desafio."

  Cenário: Inscrição depois do quinto dia do desafio
    Dado que hoje é 03/11/2026 e são 08:00
    E que o gestor criou o desafio "Novembro sem desculpas" de CINTURA de 02/11/2026 a 30/11/2026
    E que a instrutora registrou a avaliação inicial de "mariana" no desafio "Novembro sem desculpas" com cintura de 74.0 cm
    Quando o horário atual passa a ser 08/11/2026 às 08:00
    E "mariana" se inscreve no desafio "Novembro sem desculpas" com a meta de CINTURA de 71.0
    Então a inscrição no desafio é recusada com a mensagem "O prazo de inscrição do desafio foi encerrado."

  Cenário: Aluno não se inscreve duas vezes
    Dado que hoje é 03/11/2026 e são 08:00
    E que o gestor criou o desafio "Novembro sem desculpas" de CINTURA de 02/11/2026 a 30/11/2026
    E que a instrutora registrou a avaliação inicial de "mariana" no desafio "Novembro sem desculpas" com cintura de 74.0 cm
    E que "mariana" se inscreveu no desafio "Novembro sem desculpas" com a meta de CINTURA de 71.0
    Quando "mariana" se inscreve no desafio "Novembro sem desculpas" com a meta de CINTURA de 70.0
    Então a inscrição no desafio é recusada com a mensagem "Aluno já inscrito neste desafio."
