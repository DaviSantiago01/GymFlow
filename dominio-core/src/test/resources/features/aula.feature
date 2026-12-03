# language: pt
Funcionalidade: Agendar aulas coletivas e inscrever alunos
  Como gestor, quero montar a grade de aulas, e como aluno, quero me inscrever nelas,
  para que as turmas tenham professor, horário e vagas controlados

  Cenário: Detectar choque de horário do professor
    Dado uma aula das "09:00" às "10:00"
    Quando comparar com uma aula das "09:30" às "10:30"
    Então os horários se sobrepõem

  Cenário: Permitir aulas em sequência
    Dado uma aula das "09:00" às "10:00"
    Quando comparar com uma aula das "10:00" às "11:00"
    Então os horários não se sobrepõem

  Cenário: Rejeitar intervalo sem duração
    Quando criar uma aula das "10:00" às "10:00"
    Então o intervalo é inválido

  Cenário: Gestor agenda uma aula com professor disponível na modalidade que ele atende
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    Quando o gestor agenda a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 com 12 vagas
    Então a aula "Funcional" fica aberta com 12 vagas

  Cenário: Professor não dá duas aulas no mesmo horário
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Pilates" de 12/11/2026 das 19:30 às 20:30 já está agendada com 8 vagas
    Quando o gestor agenda a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 com 12 vagas
    Então a operação na aula é recusada com a mensagem "O professor já possui aula sobreposta nesse dia."

  Cenário: Aluno se inscreve em aula com vaga
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 12 vagas
    Quando "mariana" se inscreve na aula "Funcional"
    Então a aula "Funcional" tem 1 aluno inscrito

  Cenário: Aula esgotada não aceita inscrição
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 1 vagas
    E que "rafael" se inscreveu na aula "Funcional"
    Quando "mariana" se inscreve na aula "Funcional"
    Então a operação na aula é recusada com a mensagem "A aula está esgotada."

  Cenário: Aluno não se inscreve duas vezes na mesma aula
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 12 vagas
    E que "mariana" se inscreveu na aula "Funcional"
    Quando "mariana" se inscreve na aula "Funcional"
    Então a operação na aula é recusada com a mensagem "Você já está inscrito nesta aula."

  Cenário: Inscrições encerram quando a aula começa
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 12 vagas
    Quando o horário atual passa a ser 12/11/2026 às 19:05
    E "mariana" se inscreve na aula "Funcional"
    Então a operação na aula é recusada com a mensagem "As inscrições desta aula estão encerradas."

  Cenário: Cancelamento da aula cancela as inscrições
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 12 vagas
    E que "mariana" se inscreveu na aula "Funcional"
    Quando o gestor cancela a aula "Funcional"
    Então a aula "Funcional" fica cancelada e sem inscrições ativas

  Cenário: Professor só dá aula de modalidade que atende
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    Quando o gestor agenda a aula "Pedal" na modalidade "Ciclismo indoor" de 12/11/2026 das 19:00 às 20:00 com 12 vagas
    Então a operação na aula é recusada com a mensagem "O professor não atende a modalidade Ciclismo indoor."

  Cenário: Modalidade é reconhecida sem diferenciar maiúsculas e acentos
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    Quando o gestor agenda a aula "Pilates de quinta" na modalidade "pilátes" de 12/11/2026 das 19:00 às 20:00 com 10 vagas
    Então a aula "Pilates de quinta" fica aberta com 10 vagas

  Esquema do Cenário: Aula precisa caber na disponibilidade do professor
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    Quando o gestor agenda a aula "Funcional" de <data> das <inicio> às <fim> com 12 vagas
    Então a operação na aula é recusada com a mensagem "A aula precisa estar dentro da disponibilidade do professor nesse dia."

    Exemplos:
      | data       | inicio | fim   |
      | 12/11/2026 | 21:30  | 22:30 |
      | 12/11/2026 | 05:30  | 06:30 |
      | 13/11/2026 | 19:00  | 20:00 |

  Cenário: Aula de professor inativado não aceita inscrições
    Dado que hoje é 10/11/2026 e são 09:00
    E que o professor "Carlos Lima" está ativo para dar aulas
    E que a aula "Funcional" de 12/11/2026 das 19:00 às 20:00 já está agendada com 12 vagas
    E que o professor "Carlos Lima" foi inativado
    Quando "mariana" se inscreve na aula "Funcional"
    Então a operação na aula é recusada com a mensagem "O professor desta aula está inativo; as inscrições estão encerradas."
