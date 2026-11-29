# language: pt
Funcionalidade: Treinar em grupo
  Como aluno da academia
  Quero organizar um grupo com colegas e propor treinos com um professor
  Para treinar acompanhado e combinar a presença de todos com antecedência

  Contexto:
    Dado que hoje é 06/11/2026 e são 09:00
    E que a "Unidade Paulista" tem os alunos "mariana", "rafael" e "beatriz"
    E que "lucas" é aluno de outra unidade
    E que o professor "Carlos Lima" trabalha às sextas das 06:00 às 22:00

  @RN01 @RN02
  Cenário: Aluno cria um grupo e convida um colega
    Quando "mariana" cria o grupo "  Treino das Quintas  " convidando "rafael"
    Então o grupo "Treino das Quintas" é organizado por "mariana"
    E "mariana" participa do grupo "Treino das Quintas"
    E "rafael" tem um convite pendente para o grupo "Treino das Quintas"

  @RN01
  Esquema do Cenário: Nome do grupo inválido
    Quando "mariana" cria o grupo "<nome>" convidando "rafael"
    Então o grupo recusa a operação com a mensagem "Informe um nome de 1 a 60 caracteres"

    Exemplos:
      | nome                                                              |
      |                                                                   |
      | Grupo de treino funcional das quintas no fim da tarde da Paulista |

  @RN02
  Cenário: Somente o organizador renomeia o grupo
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "rafael" tenta renomear o grupo "Treino das Quintas" para "Grupo do Rafael"
    Então o grupo recusa a operação com a mensagem "Somente o organizador pode administrar o grupo"

  @RN03
  Cenário: Convite somente para alunos da mesma unidade
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" convida "lucas" para o grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "Convide somente alunos da mesma academia"

  @RN03
  Cenário: Membro não recebe novo convite
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" convida "rafael" para o grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "Aluno já participa do grupo ou possui convite pendente"

  @RN03
  Esquema do Cenário: Convidado responde ao convite de entrada
    Dado que "mariana" criou o grupo "Treino das Quintas" convidando "rafael"
    Quando "rafael" <resposta> o convite para o grupo "Treino das Quintas"
    Então "rafael" <situacao> do grupo "Treino das Quintas"

    Exemplos:
      | resposta | situacao     |
      | aceita   | participa    |
      | recusa   | não participa |

  @RN03
  Cenário: Somente o convidado responde ao próprio convite
    Dado que "mariana" criou o grupo "Treino das Quintas" convidando "rafael"
    Quando "beatriz" tenta aceitar o convite de "rafael" para o grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "Somente o destinatário pode responder ao convite"

  @RN04 @RN09
  Cenário: Organizador propõe um treino com professor
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" em 06/11/2026 às 18:00 com "Carlos Lima"
    Então o treino das 18:00 tem prazo de confirmação até as 17:00
    E a presença de "mariana" no treino das 18:00 está "confirmada"
    E a presença de "rafael" no treino das 18:00 está "pendente"

  @RN04
  Cenário: Treino precisa de mais de uma hora de antecedência
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" em 06/11/2026 às 10:00 com "Carlos Lima"
    Então o grupo recusa a operação com a mensagem "O treino deve começar daqui a mais de uma hora, pois a confirmação encerra uma hora antes"

  @RN09
  Cenário: Treino fora dos horários oferecidos
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" em 06/11/2026 às 18:30 com "Carlos Lima"
    Então o grupo recusa a operação com a mensagem "Escolha um dos horários oferecidos: em hora cheia, das 6h às 21h."

  @RN10
  Cenário: Professor fora da sua jornada
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" em 07/11/2026 às 10:00 com "Carlos Lima"
    Então o grupo recusa a operação com a mensagem "O professor escolhido não trabalha nesse horário."

  @RN10
  Cenário: Professor já conduz outro treino de grupo no horário
    Dado que "beatriz" organiza o grupo "Funcional de Sexta" com treino em 06/11/2026 às 18:00 com "Carlos Lima"
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" em 06/11/2026 às 18:00 com "Carlos Lima"
    Então o grupo recusa a operação com a mensagem "O professor escolhido já conduz outro treino de grupo nesse horário."

  @RN05
  Cenário: Membro confirma a presença
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    Quando "rafael" confirma a presença no treino das 18:00
    Então a presença de "rafael" no treino das 18:00 está "confirmada"

  @RN05
  Cenário: Somente o convidado responde à própria presença
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    Quando "mariana" tenta confirmar a presença de "rafael" no treino das 18:00
    Então o grupo recusa a operação com a mensagem "Somente o destinatário pode alterar sua presença"

  @RN06
  Cenário: Prazo de confirmação encerrado
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    Quando o horário atual passa a ser 06/11/2026 às 17:00
    E as confirmações vencidas são encerradas
    Então a presença de "rafael" no treino das 18:00 está "expirada"
    E a presença de "mariana" no treino das 18:00 está "confirmada"

  @RN06
  Cenário: Confirmação depois do prazo
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    Quando o horário atual passa a ser 06/11/2026 às 17:00
    E "rafael" confirma a presença no treino das 18:00
    Então o grupo recusa a operação com a mensagem "Convite já respondido, cancelado ou prazo encerrado"

  @RN07
  Esquema do Cenário: Cancelamento da presença até uma hora antes
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando o horário atual passa a ser 06/11/2026 às <hora>
    E "rafael" cancela a presença no treino das 18:00
    Então a presença de "rafael" no treino das 18:00 está "<situacao>"

    Exemplos:
      | hora  | situacao   |
      | 16:00 | cancelada  |
      | 17:00 | cancelada  |
      | 17:01 | confirmada |

  @RN08
  Cenário: Membro com presença confirmada não sai do grupo
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando "rafael" sai do grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "Cancele sua presença nos treinos futuros antes de sair"

  @RN08
  Cenário: Organizador não sai, encerra o grupo
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" sai do grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "O organizador deve encerrar o grupo para deixar a administração"

  @RN08
  Cenário: Encerramento cancela os treinos futuros e preserva o histórico
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino em 06/11/2026 às 18:00 com "Carlos Lima"
    Quando "mariana" encerra o grupo "Treino das Quintas"
    Então o grupo "Treino das Quintas" fica encerrado
    E o treino das 18:00 fica cancelado
    E "rafael" não participa do grupo "Treino das Quintas"
    E o histórico do grupo "Treino das Quintas" mantém 2 participações
