# language: pt
Funcionalidade: Cadastrar e gerenciar alunos
  Como gestor da academia
  Quero cadastrar, bloquear e excluir alunos
  Para manter o cadastro da academia correto e com histórico

  Contexto:
    Dado que hoje é 10/11/2026 e são 09:00
    E que o gestor "fernanda.lima" está na gestão de alunos
    E que a aluna "Mariana Costa" está cadastrada com o CPF "529.982.247-25" e o e-mail "mariana.costa@email.com"

  @RN002 @RN011
  Cenário: Gestor cadastra um aluno adulto
    Quando o gestor cadastra "Rafael Lima" nascido em 15/03/1995 com o CPF "123.456.789-09" e o e-mail "rafael.lima@email.com"
    Então "Rafael Lima" fica ativo no cadastro de alunos
    E o histórico de "Rafael Lima" registra "Cadastro realizado pela administração"

  @RN001
  Cenário: CPF já usado por outro aluno
    Quando o gestor cadastra "Rafael Lima" nascido em 15/03/1995 com o CPF "529.982.247-25" e o e-mail "rafael.lima@email.com"
    Então o cadastro do aluno é recusado com a mensagem "Já existe outro aluno cadastrado com este CPF"

  @RN005
  Cenário: E-mail já usado por outro aluno
    Quando o gestor cadastra "Rafael Lima" nascido em 15/03/1995 com o CPF "123.456.789-09" e o e-mail "mariana.costa@email.com"
    Então o cadastro do aluno é recusado com a mensagem "Já existe outro aluno cadastrado com este e-mail"

  @RN002
  Cenário: Nome muito curto
    Quando o gestor cadastra "Al" nascido em 15/03/1995 com o CPF "123.456.789-09" e o e-mail "al@email.com"
    Então o cadastro do aluno é recusado com a mensagem "Informe o nome do aluno com 3 a 100 caracteres"

  @RN003
  Cenário: Data de nascimento no futuro
    Quando o gestor cadastra "Rafael Lima" nascido em 15/03/2027 com o CPF "123.456.789-09" e o e-mail "rafael.lima@email.com"
    Então o cadastro do aluno é recusado com a mensagem "A data de nascimento não pode ser posterior à data atual"

  @RN004
  Cenário: Menor de idade sem responsável legal
    Quando o gestor cadastra "Lucas Almeida" nascido em 20/05/2012 com o CPF "987.654.321-00" e o e-mail "lucas.almeida@email.com"
    Então o cadastro do aluno é recusado com a mensagem "Alunos menores de 18 anos devem ter um responsável legal"

  @RN004
  Cenário: Menor de idade com responsável legal
    Quando o gestor cadastra "Lucas Almeida" nascido em 20/05/2012 com o CPF "987.654.321-00", o e-mail "lucas.almeida@email.com" e a responsável "Patrícia Almeida" de CPF "246.813.579-28"
    Então "Lucas Almeida" fica ativo no cadastro de alunos

  @RN011
  Cenário: Bloqueio do aluno fica no histórico
    Quando o gestor bloqueia "Mariana Costa" pelo motivo "Pendência na documentação"
    Então "Mariana Costa" fica bloqueada
    E o histórico de "Mariana Costa" registra "Bloqueio: Pendência na documentação"

  Cenário: Aluno já bloqueado não recebe outro bloqueio
    Dado que o gestor bloqueou "Mariana Costa" pelo motivo "Pendência na documentação"
    Quando o gestor bloqueia "Mariana Costa" pelo motivo "Mensalidade em atraso"
    Então o cadastro do aluno é recusado com a mensagem "O aluno já possui um bloqueio ativo"

  @RN010
  Cenário: Aluno sem nenhum registro é excluído
    Quando o gestor exclui "Mariana Costa"
    Então "Mariana Costa" não aparece mais no cadastro

  @RN010
  Cenário: Aluno com frequência registrada é apenas desativado
    Dado que "Mariana Costa" já tem frequência registrada na academia
    Quando o gestor exclui "Mariana Costa"
    Então "Mariana Costa" continua no cadastro, mas inativa

  Cenário: Somente o gestor administra o cadastro
    Dado que quem está usando o sistema é o aluno "rafael.lima"
    Quando o gestor cadastra "Beatriz Souza" nascido em 02/02/1999 com o CPF "135.792.468-28" e o e-mail "beatriz.souza@email.com"
    Então o cadastro do aluno é recusado com a mensagem "Ação não autorizada"
