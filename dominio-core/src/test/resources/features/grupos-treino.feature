# language: pt
Funcionalidade: Treinar em grupo
  Como aluno da academia
  Quero organizar um grupo com colegas e marcar treinos nas aulas da grade
  Para treinar acompanhado e combinar a presença de todos com antecedência

  Contexto:
    Dado que hoje é 06/11/2026 e são 09:00
    E que a "Unidade Paulista" tem os alunos "mariana", "rafael" e "beatriz"
    E que "lucas" é aluno de outra unidade
    E que a grade tem a aula "Musculação das 18h" em 06/11/2026 às 18:00 com 20 vagas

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
  Cenário: Organizador propõe um treino em uma aula da grade
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Musculação das 18h"
    Então o treino das 18:00 tem prazo de confirmação até as 17:00
    E a presença de "mariana" no treino das 18:00 está "confirmada"
    E a presença de "rafael" no treino das 18:00 está "pendente"
    E "mariana" está inscrito na aula "Musculação das 18h"
    E a aula "Musculação das 18h" tem 19 vagas livres

  @RN04
  Cenário: Treino precisa de mais de uma hora de antecedência
    Dado que a grade tem a aula "Musculação das 10h" em 06/11/2026 às 10:00 com 20 vagas
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Musculação das 10h"
    Então o grupo recusa a operação com a mensagem "O treino deve começar daqui a mais de uma hora, pois a confirmação encerra uma hora antes"
    E a aula "Musculação das 10h" tem 20 vagas livres

  @RN09
  Cenário: Aula lotada não aceita a proposta
    Dado que a grade tem a aula "Pilates das 18h" de "Pilates" com "Bruno Alves" em 06/11/2026 às 18:00 com 1 vaga
    E que "beatriz" já se inscreveu pela grade na aula "Pilates das 18h"
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Pilates das 18h"
    Então o grupo recusa a operação com a mensagem "A aula está esgotada."

  @RN09
  Cenário: Organizador já inscrito na aula
    Dado que "mariana" já se inscreveu pela grade na aula "Musculação das 18h"
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Musculação das 18h"
    Então o grupo recusa a operação com a mensagem "Você já está inscrito nesta aula."
    E a aula "Musculação das 18h" tem 19 vagas livres

  @RN09
  Cenário: Grupo não marca dois treinos na mesma aula
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Musculação das 18h"
    Então o grupo recusa a operação com a mensagem "O grupo já tem um treino marcado nesta aula."
    E a aula "Musculação das 18h" tem 19 vagas livres

  @RN09
  Cenário: Confirmar a presença ocupa uma vaga da aula
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando "rafael" confirma a presença no treino das 18:00
    Então "rafael" está inscrito na aula "Musculação das 18h"
    E a aula "Musculação das 18h" tem 18 vagas livres

  @RN09
  Cenário: Inscrições feitas na grade e no grupo disputam as mesmas vagas
    Dado que a grade tem a aula "Pilates das 18h" de "Pilates" com "Bruno Alves" em 06/11/2026 às 18:00 com 2 vagas
    E que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Pilates das 18h"
    E que "beatriz" já se inscreveu pela grade na aula "Pilates das 18h"
    Quando "rafael" confirma a presença no treino das 18:00
    Então o grupo recusa a operação com a mensagem "A aula está esgotada."
    E a presença de "rafael" no treino das 18:00 está "pendente"
    E "rafael" não está inscrito na aula "Pilates das 18h"

  @RN09
  Cenário: Cancelar o treino libera as vagas na aula
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando "mariana" cancela o treino das 18:00
    Então o treino das 18:00 fica cancelado
    E "mariana" não está inscrito na aula "Musculação das 18h"
    E "rafael" não está inscrito na aula "Musculação das 18h"
    E a aula "Musculação das 18h" tem 20 vagas livres

  @RN09
  Cenário: Cancelar a inscrição pela grade cancela a presença no treino
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando "rafael" cancela a inscrição na aula "Musculação das 18h" pela grade
    Então a presença de "rafael" no treino das 18:00 está "cancelada"
    E a presença de "mariana" no treino das 18:00 está "confirmada"
    E a aula "Musculação das 18h" tem 19 vagas livres

  @RN10
  Cenário: Academia cancela a aula e o treino do grupo é cancelado junto
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando a academia cancela a aula "Musculação das 18h"
    Então o treino das 18:00 fica cancelado
    E a presença de "rafael" no treino das 18:00 está "cancelada"
    E "mariana" não está inscrito na aula "Musculação das 18h"

  @RN10
  Cenário: Aula cancelada não recebe treino
    Dado que a aula "Musculação das 18h" foi cancelada
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Musculação das 18h"
    Então o grupo recusa a operação com a mensagem "Escolha uma aula aberta da grade."

  @RN11
  Cenário: Treino assume a modalidade e o professor da aula
    Dado que a grade tem a aula "Pilates das 18h" de "Pilates" com "Bruno Alves" em 06/11/2026 às 18:00 com 12 vagas
    E que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" propõe um treino do grupo "Treino das Quintas" na aula "Pilates das 18h"
    Então o treino das 18:00 é de "Pilates" com "Bruno Alves"
    E a aula "Pilates das 18h" tem 11 vagas livres
    E a aula "Musculação das 18h" tem 20 vagas livres

  @RN05
  Cenário: Membro confirma a presença
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando "rafael" confirma a presença no treino das 18:00
    Então a presença de "rafael" no treino das 18:00 está "confirmada"

  @RN05
  Cenário: Somente o convidado responde à própria presença
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando "mariana" tenta confirmar a presença de "rafael" no treino das 18:00
    Então o grupo recusa a operação com a mensagem "Somente o destinatário pode alterar sua presença"

  @RN06
  Cenário: Prazo de confirmação encerrado
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando o horário atual passa a ser 06/11/2026 às 17:00
    E as confirmações vencidas são encerradas
    Então a presença de "rafael" no treino das 18:00 está "expirada"
    E a presença de "mariana" no treino das 18:00 está "confirmada"

  @RN06
  Cenário: Confirmação depois do prazo
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando o horário atual passa a ser 06/11/2026 às 17:00
    E "rafael" confirma a presença no treino das 18:00
    Então o grupo recusa a operação com a mensagem "Convite já respondido, cancelado ou prazo encerrado"

  @RN07 @RN09
  Esquema do Cenário: Cancelamento da presença até uma hora antes
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando o horário atual passa a ser 06/11/2026 às <hora>
    E "rafael" cancela a presença no treino das 18:00
    Então a presença de "rafael" no treino das 18:00 está "<situacao>"
    E a aula "Musculação das 18h" tem <vagas> vagas livres

    Exemplos:
      | hora  | situacao   | vagas |
      | 16:00 | cancelada  | 19    |
      | 17:00 | cancelada  | 19    |
      | 17:01 | confirmada | 18    |

  @RN08
  Cenário: Membro com presença confirmada não sai do grupo
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    E que "rafael" confirmou a presença no treino das 18:00
    Quando "rafael" sai do grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "Cancele sua presença nos treinos futuros antes de sair"

  @RN08
  Cenário: Organizador não sai, encerra o grupo
    Dado que "mariana" organiza o grupo "Treino das Quintas" com "rafael" como membro
    Quando "mariana" sai do grupo "Treino das Quintas"
    Então o grupo recusa a operação com a mensagem "O organizador deve encerrar o grupo para deixar a administração"

  @RN08 @RN09
  Cenário: Encerramento cancela os treinos futuros e preserva o histórico
    Dado que o grupo "Treino das Quintas" de "mariana" com "rafael" tem treino na aula "Musculação das 18h"
    Quando "mariana" encerra o grupo "Treino das Quintas"
    Então o grupo "Treino das Quintas" fica encerrado
    E o treino das 18:00 fica cancelado
    E "rafael" não participa do grupo "Treino das Quintas"
    E o histórico do grupo "Treino das Quintas" mantém 2 participações
    E a aula "Musculação das 18h" tem 20 vagas livres
