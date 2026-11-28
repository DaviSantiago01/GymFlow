# language: pt
Funcionalidade: Criar conta de aluno
  Como visitante da academia
  Quero criar minha conta de aluno
  Para reservar armários, avaliar meus treinos e participar de grupos de treino

  Contexto:
    Dado que já existe a conta de aluno "mariana.costa"

  Cenário: Conta criada com dados válidos
    Quando o visitante "Rafael Lima" cria a conta "rafael.lima" com a senha "treino2026" e a confirmação "treino2026"
    Então a conta de aluno "rafael.lima" passa a existir em nome de "Rafael Lima"
    E o aluno "rafael.lima" já pode entrar com a senha cadastrada

  Cenário: Usuário e nome são normalizados
    Quando o visitante "  Beatriz Souza  " cria a conta "  Beatriz.Souza " com a senha "treino2026" e a confirmação "treino2026"
    Então a conta de aluno "beatriz.souza" passa a existir em nome de "Beatriz Souza"

  @RN002
  Cenário: Nome de usuário já em uso
    Quando o visitante "Mariana Silva" cria a conta "Mariana.Costa" com a senha "treino2026" e a confirmação "treino2026"
    Então a criação da conta é recusada com a mensagem "Este nome de usuário já está em uso"

  @RN001
  Esquema do Cenário: Usuário fora do padrão
    Quando o visitante "Rafael Lima" cria a conta "<usuario>" com a senha "treino2026" e a confirmação "treino2026"
    Então a criação da conta é recusada com a mensagem "O usuário deve ter de 3 a 40 caracteres: letras, números, ponto, hífen ou sublinhado"

    Exemplos:
      | usuario     |
      | ra          |
      | rafael lima |
      | rafael@lima |
      | .rafael     |

  @RN001
  Cenário: Senha curta
    Quando o visitante "Rafael Lima" cria a conta "rafael.lima" com a senha "treino" e a confirmação "treino"
    Então a criação da conta é recusada com a mensagem "A senha deve ter pelo menos 8 caracteres e no máximo 72 bytes"

  @RN001
  Cenário: Confirmação diferente da senha
    Quando o visitante "Rafael Lima" cria a conta "rafael.lima" com a senha "treino2026" e a confirmação "treino2025"
    Então a criação da conta é recusada com a mensagem "As senhas não conferem"
    Mas a conta de aluno "rafael.lima" não existe

  @RN001
  Cenário: Nome muito curto
    Quando o visitante "R" cria a conta "rafael.lima" com a senha "treino2026" e a confirmação "treino2026"
    Então a criação da conta é recusada com a mensagem "Informe um nome com 2 a 100 caracteres"
