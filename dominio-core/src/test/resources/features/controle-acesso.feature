# language: pt
Funcionalidade: Controlar a entrada e a saída dos alunos
  Como recepção da academia
  Quero registrar a entrada e a saída dos alunos
  Para impedir acessos irregulares e acompanhar a frequência

  Contexto:
    Dado que hoje é 10/11/2026 e são 07:00
    E que a academia funciona das 06:00 às 22:00, comporta 3 alunos ao mesmo tempo e permite 4 horas de permanência
    E que a recepção "fernanda.lima" está registrando os acessos
    E que "Mariana Costa" tem matrícula ativa e mensalidades em dia

  @RN006
  Cenário: Entrada registrada para aluno em dia
    Quando a recepção registra a entrada de "Mariana Costa"
    Então "Mariana Costa" consta como presente desde 07:00

  @RN001
  Cenário: Aluno sem matrícula ativa não entra
    Dado que "Rafael Lima" está cadastrado sem matrícula ativa
    Quando a recepção registra a entrada de "Rafael Lima"
    Então o acesso é negado com a mensagem "Entrada negada: o aluno não possui matrícula ativa"

  @RN002
  Cenário: Mensalidade em atraso impede a entrada
    Dado que "Mariana Costa" tem mensalidade em atraso
    Quando a recepção registra a entrada de "Mariana Costa"
    Então o acesso é negado com a mensagem "Entrada negada: o plano está fora da validade, com mensalidade em atraso"

  @RN003
  Cenário: Entrada fora do horário de funcionamento
    Quando o horário atual passa a ser 10/11/2026 às 22:30
    E a recepção registra a entrada de "Mariana Costa"
    Então o acesso é negado com a mensagem "Entrada negada: o plano permite entradas das 06:00 às 22:00"

  @RN004
  Cenário: Aluno bloqueado não entra
    Dado que "Mariana Costa" foi bloqueada pelo motivo "Pendência na documentação"
    Quando a recepção registra a entrada de "Mariana Costa"
    Então o acesso é negado com a mensagem "Entrada negada: o aluno está bloqueado (Pendência na documentação)"

  @RN005
  Cenário: Segunda entrada sem registrar a saída
    Dado que a entrada de "Mariana Costa" já foi registrada
    Quando a recepção registra a entrada de "Mariana Costa"
    Então o acesso é negado com a mensagem "O aluno já está na academia. Registre a saída antes de uma nova entrada"

  @RN007 @RN008
  Cenário: Saída registrada encerra a permanência
    Dado que a entrada de "Mariana Costa" já foi registrada
    Quando o horário atual passa a ser 10/11/2026 às 08:15
    E a recepção registra a saída de "Mariana Costa"
    Então a permanência de "Mariana Costa" fica registrada das 07:00 às 08:15

  @RN009
  Cenário: Permanência acima do limite fica marcada para verificação
    Dado que a entrada de "Mariana Costa" já foi registrada
    Quando o horário atual passa a ser 10/11/2026 às 11:30
    E a recepção registra a saída de "Mariana Costa"
    Então a permanência de "Mariana Costa" fica marcada para verificação

  @RN007
  Cenário: Saída sem entrada aberta
    Quando a recepção registra a saída de "Mariana Costa"
    Então o acesso é negado com a mensagem "Não há entrada aberta para este aluno"

  @RN010
  Cenário: Academia lotada
    Dado que "Rafael Lima", "Beatriz Souza" e "Lucas Almeida" já estão treinando na academia
    Quando a recepção registra a entrada de "Mariana Costa"
    Então o acesso é negado com a mensagem "Entrada negada: a academia atingiu a capacidade máxima de 3 alunos"
