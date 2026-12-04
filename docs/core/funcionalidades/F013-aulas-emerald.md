# F013 - Agendamento e gestão de aulas

Gestores e instrutores gerenciam turmas; alunos consultam a grade, inscrevem-se e acompanham o histórico.

## Regras de negócio

### RN001 - Cadastro da turma

Título, modalidade, data, horário e professor ativo são obrigatórios. O limite de vagas deve ser maior que zero e não pode ficar abaixo da ocupação atual.

A modalidade precisa ser uma das especialidades do professor no cadastro da equipe (F008), sem diferenciar maiúsculas e acentos; caso contrário a aula é recusada com "O professor não atende a modalidade X.". O horário da aula precisa caber inteiro em uma disponibilidade do professor no dia da semana da aula; caso contrário: "A aula precisa estar dentro da disponibilidade do professor nesse dia.". As duas regras valem no cadastro e na edição e ficam em `AulaServico`.

### RN002 - Choque de horário

Um mesmo professor não pode ministrar aulas com horários sobrepostos no mesmo dia.

### RN003 - Inscrição e lotação

O aluno não pode manter inscrição duplicada na mesma turma. Turmas canceladas ou lotadas não aceitam novas inscrições; cancelar uma inscrição reabre a vaga. Turmas cujo professor foi inativado também não aceitam inscrições ("O professor desta aula está inativo; as inscrições estão encerradas.").

### RN004 - Cancelamento pelo aluno

O aluno pode cancelar até 30 minutos antes do início. A partir desse limite, a inscrição permanece no histórico e não pode ser cancelada.

### RN005 - Cancelamento pela academia

Ao cancelar uma turma, todas as inscrições ativas passam a canceladas pela academia e cada aluno inscrito recebe uma notificação persistida.

### RN006 - Histórico

Inscrições canceladas e concluídas permanecem associadas à turma e ao cadastro real do aluno.

### RN007 - Agendamento pela grade: data, horário e aula

O aluno agenda em três passos, e o organizador de um grupo marca o treino do
grupo da mesma forma:

1. Escolhe a data (hoje ou adiante; data passada é recusada com "Escolha hoje ou
   uma data futura.").
2. Vê a grade completa do dia: uma faixa de uma hora para cada hora de
   funcionamento da academia (dias úteis das 6h às 22h, sábado das 8h às 14h,
   domingo das 8h às 12h), cada uma com a quantidade de aulas. Faixas que já
   passaram ficam encerradas. Uma aula marcada fora do funcionamento ganha a sua
   faixa, para não ficar escondida (`GradeHorarios`).
3. Escolhe a faixa e vê as aulas abertas que começam nela, com modalidade,
   professor, horário e vagas; escolhe uma e confirma. Sem aula na faixa, a tela
   mostra "Não há aula marcada neste horário.".

Só aparecem aulas abertas, de professor ativo e que ainda não começaram. Aula
esgotada ou em que o aluno já está inscrito aparece, mas não pode ser escolhida.
No treino de grupo, a aula também precisa começar daqui a mais de uma hora (a
confirmação encerra uma hora antes). Rotas:
`GET /backend/core/aulas-desafios/grade?data=` (aluno) e
`GET /backend/core/grupo-treino/{g}/horarios?data=` (organizador). O cancelamento
de uma inscrição é feito em Meus agendamentos.

### Grade de desenvolvimento

No perfil desenvolvimento, a cada inicialização a aplicação garante modalidades
(especialidades) e disponibilidade aos profissionais de exemplo e cria, para cada
professor ativo com modalidade, uma aula de 50 minutos por dia de disponibilidade
nas próximas duas semanas, dentro do seu horário e em uma de suas modalidades.
Dias em que o professor já tem aula ficam como estão. As aulas são cadastradas
pelo serviço de domínio, com as mesmas validações da gestão, e servem para o
aluno agendar aulas e para os grupos marcarem treinos.
