# Modelo de Análise — Diagrama de Casos de Uso

## Atores do Sistema

- **Usuário (Generalização):** Qualquer ator que acessa o sistema mediante login obrigatório (usuário e senha).
- **Aluno:** Realiza e cancela matrículas durante o período aberto e acompanha suas disciplinas.
- **Professor:** Consulta a lista de alunos matriculados em suas disciplinas.
- **Secretaria:** Gera o currículo semestral, mantém cursos, disciplinas, professores e alunos, e gerencia o período de matrículas.
- **Sistema de Cobranças (Ator Externo):** Recebe notificação quando um aluno se inscreve no semestre.

## Diagrama de Casos de Uso

```mermaid
flowchart LR
    Usuario(["Usuário"])
    Aluno(["Aluno"])
    Professor(["Professor"])
    Secretaria(["Secretaria"])
    Cobranca(["Sistema de Cobranças"])

    Aluno --> Usuario
    Professor --> Usuario
    Secretaria --> Usuario

    subgraph Sistema["Sistema de Matrículas Universitárias"]
        UC01["UC01 - Realizar Login"]
        UC02["UC02 - Matricular-se em Disciplinas"]
        UC03["UC03 - Cancelar Matrícula"]
        UC04["UC04 - Consultar Minhas Matrículas"]
        UC05["UC05 - Notificar Sistema de Cobranças"]
        UC06["UC06 - Consultar Alunos por Disciplina"]
        UC07["UC07 - Gerenciar Cursos"]
        UC08["UC08 - Gerenciar Disciplinas e Currículo"]
        UC09["UC09 - Gerenciar Professores e Alunos"]
        UC10["UC10 - Gerenciar Período de Matrículas"]
    end

    Usuario --- UC01
    Aluno --- UC02
    Aluno --- UC03
    Aluno --- UC04
    UC02 -.->|"<<include>>"| UC05
    UC05 --- Cobranca
    Professor --- UC06
    Secretaria --- UC07
    Secretaria --- UC08
    Secretaria --- UC09
    Secretaria --- UC10
```

## Regras de Negócio Mapeadas

1. **Autenticação obrigatória:** Todo acesso exige validação de usuário e senha (`UC01`).
2. **Limites por aluno:** Até **4 disciplinas obrigatórias (1ª opção)** e até **2 disciplinas optativas (alternativas)** (`UC02`).
3. **Lotação máxima:** Máximo de **60 alunos** por disciplina; ao atingir 60, novas matrículas nessa disciplina são encerradas (`UC02`).
4. **Ativação mínima:** Ao final do período de matrículas, disciplinas com **menos de 3 alunos** são canceladas; com **3 ou mais**, permanecem ativas (`UC10`).
5. **Período de matrículas:** Matrículas e cancelamentos só ocorrem enquanto o período estiver aberto (`UC02`, `UC03`, `UC10`).
6. **Cobrança:** Ao concluir inscrição no semestre, o sistema de cobranças é notificado (`UC05`).
