# language: pt
Funcionalidade: Quadro de professores acompanha o cadastro da equipe
  Como aluno, quero avaliar só professores que existem de verdade na equipe da academia,
  para que o quadro de avaliações mostre as mesmas pessoas que dão as aulas

  Cenário: RN006 - Profissional cadastrado ganha um perfil avaliável com o mesmo nome
    Quando o cadastro da equipe avisa que o profissional "1" se chama "Larissa Menezes"
    Então o quadro tem 1 perfil
    E o perfil do profissional "1" se chama "Larissa Menezes"

  Cenário: RN006 - Perfil acompanha a troca de nome e mantém a biografia
    Dado que o profissional "1" tem o perfil "Bruno Almeida" com a biografia "Especialista em força"
    Quando o cadastro da equipe avisa que o profissional "1" se chama "Bruno Almeida Souza"
    Então o quadro tem 1 perfil
    E o perfil do profissional "1" se chama "Bruno Almeida Souza"
    E o perfil do profissional "1" mantém a biografia "Especialista em força"

  Cenário: RN006 - Avisos repetidos não duplicam o perfil
    Quando o cadastro da equipe avisa que o profissional "1" se chama "Larissa Menezes"
    E o cadastro da equipe avisa que o profissional "1" se chama "Larissa Menezes"
    Então o quadro tem 1 perfil

  Cenário: RN006 - Sincronização cobre a equipe gravada fora do cadastro
    Dado que o profissional "1" tem o perfil "Bruno Almeida" com a biografia "Especialista em força"
    Quando o quadro é sincronizado com a equipe "1:Bruno Almeida, 2:Larissa Menezes, 3:Thiago Moura"
    Então o quadro tem 3 perfis
    E o perfil do profissional "3" se chama "Thiago Moura"
