# Sistema de Matrículas Universitárias

> Sistema web para gerenciamento de matrículas acadêmicas, currículos semestrais, turmas e notificações de cobrança — Laboratório 03 (DIAW - Engenharia de Software, PUC Minas).

---

## Status do Projeto

![Java](https://img.shields.io/badge/Java-25-1E40AF?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.x-1E40AF?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-1E40AF?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-1E40AF?style=for-the-badge&logo=react&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-1E40AF?style=for-the-badge&logo=mongodb&logoColor=white)

---

## Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Modelo de Análise — Casos de Uso](#modelo-de-análise--casos-de-uso)
- [Histórias de Usuário](#histórias-de-usuário)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Instalação e Execução](#instalação-e-execução)
- [Estrutura de Pastas](#estrutura-de-pastas)
- [Autores](#autores)
- [Agradecimentos](#agradecimentos)
- [Licença](#licença)

---

## Sobre o Projeto

O **Sistema de Matrículas Universitárias** informatiza o processo semestral de inscrição de alunos em disciplinas, geração de currículos pela secretaria e acompanhamento de turmas pelos professores.

- **Motivação:** Substituir controles manuais de matrícula por um fluxo centralizado com validação automática de vagas, limites de disciplinas e status de turmas.
- **Problema resolvido:** Garante o cumprimento das regras acadêmicas (máximo de 4 obrigatórias e 2 optativas, teto de 60 alunos por disciplina, mínimo de 3 alunos para ativação ao fim do período) e notifica automaticamente o sistema de cobranças após a inscrição do aluno.
- **Contexto:** Projeto acadêmico da disciplina **DIAW** (Desenvolvimento e Integração de Aplicações Web) — Engenharia de Software, PUC Minas, ministrada pelo Prof. João Paulo Carneiro Aramuni.

---

## Funcionalidades Principais

- **Autenticação Obrigatória:** Login com usuário e senha para os três perfis (`ALUNO`, `PROFESSOR`, `SECRETARIA`).
- **Gestão Acadêmica (Secretaria):** Cadastro de cursos, disciplinas, professores, alunos, geração do currículo semestral e abertura/encerramento do período de matrículas.
- **Matrícula e Cancelamento (Aluno):** Seleção de até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas (alternativas) durante o período aberto, com cancelamento permitido.
- **Controle de Vagas e Turmas:** Bloqueio automático ao atingir 60 alunos e cancelamento de disciplinas com menos de 3 inscritos ao encerrar o período.
- **Consulta de Turmas (Professor):** Visualização dos alunos matriculados em cada disciplina sob sua responsabilidade.
- **Notificação de Cobrança:** Registro de notificação ao sistema de cobranças sempre que o aluno efetiva sua inscrição no semestre.

---

## Modelo de Análise — Casos de Uso

Diagrama detalhado também disponível em [`docs/diagrama-casos-de-uso.md`](./docs/diagrama-casos-de-uso.md).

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

---

## Histórias de Usuário

### Épico 1 — Autenticação e Acesso

- **US01 — Login no Sistema**  
  **Como** usuário (Aluno, Professor ou Secretaria),  
  **quero** autenticar-me com meu usuário e senha,  
  **para** acessar apenas as funcionalidades correspondentes ao meu perfil.  
  **Critérios de Aceitação:**
  - O sistema deve validar usuário e senha armazenados no banco.
  - Credenciais inválidas devem retornar mensagem clara de erro sem liberar acesso.
  - Usuários autenticados são direcionados à visão do seu perfil.

---

### Épico 2 — Gestão Acadêmica (Secretaria)

- **US02 — Gerenciar Cursos**  
  **Como** membro da Secretaria,  
  **quero** cadastrar e listar cursos com nome e número de créditos,  
  **para** estruturar a oferta acadêmica da universidade.  
  **Critérios de Aceitação:**
  - Todo curso possui nome e quantidade de créditos positiva.

- **US03 — Gerenciar Disciplinas e Currículo Semestral**  
  **Como** membro da Secretaria,  
  **quero** criar disciplinas vinculadas a um curso e a um professor, definindo se são obrigatórias ou optativas no currículo do semestre,  
  **para** disponibilizá-las no período de matrículas.  
  **Critérios de Aceitação:**
  - Cada disciplina inicia com limite máximo de 60 vagas.
  - A disciplina é vinculada a um curso e a um professor responsável.

- **US04 — Gerenciar Professores e Alunos**  
  **Como** membro da Secretaria,  
  **quero** cadastrar professores e alunos com suas credenciais de acesso,  
  **para** que possam utilizar o sistema de matrículas.

- **US05 — Abrir e Encerrar Período de Matrículas**  
  **Como** membro da Secretaria,  
  **quero** abrir e encerrar o período de matrículas do semestre,  
  **para** controlar quando alunos podem se matricular ou cancelar e consolidar as turmas ativas.  
  **Critérios de Aceitação:**
  - Alunos só podem se matricular ou cancelar enquanto o período estiver aberto.
  - Ao encerrar o período, disciplinas com **menos de 3 alunos** são marcadas como **CANCELADA**.
  - Disciplinas com **3 ou mais alunos** permanecem **ATIVA** para o semestre seguinte.

---

### Épico 3 — Matrículas (Aluno)

- **US06 — Matricular-se em Disciplinas**  
  **Como** Aluno,  
  **quero** me matricular em até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas (alternativas) durante o período de matrículas,  
  **para** cursar as matérias do meu semestre.  
  **Critérios de Aceitação:**
  - Não permitir mais de 4 disciplinas obrigatórias nem mais de 2 optativas por semestre.
  - Não permitir matrícula em disciplina que já atingiu **60 alunos** (inscrições encerradas).
  - Não permitir matrícula duplicada na mesma disciplina.
  - Só permitir matrícula quando o período de matrículas estiver aberto.

- **US07 — Cancelar Matrícula**  
  **Como** Aluno,  
  **quero** cancelar uma matrícula realizada anteriormente enquanto o período estiver aberto,  
  **para** ajustar minha grade antes do fechamento do semestre.  
  **Critérios de Aceitação:**
  - Só é possível cancelar com o período de matrículas aberto.
  - A vaga é liberada imediatamente na disciplina.

- **US08 — Notificação ao Sistema de Cobranças**  
  **Como** Sistema de Matrículas,  
  **quero** notificar o sistema de cobranças quando um aluno se inscreve no semestre,  
  **para** que o aluno seja cobrado pelas disciplinas matriculadas.  
  **Critérios de Aceitação:**
  - Toda inscrição/atualização de matrícula no semestre gera um registro de notificação para o sistema de cobranças contendo aluno, semestre e lista de disciplinas.

---

### Épico 4 — Acompanhamento Docente (Professor)

- **US09 — Consultar Alunos Matriculados**  
  **Como** Professor,  
  **quero** visualizar as disciplinas que ministro e a lista de alunos matriculados em cada uma,  
  **para** acompanhar a composição das minhas turmas.  
  **Critérios de Aceitação:**
  - O professor visualiza suas disciplinas, quantidade de inscritos, status da turma e nomes dos alunos matriculados.

---

## Tecnologias Utilizadas

### Front-end
- **Biblioteca:** React
- **Build Tool:** Vite
- **Estilização:** CSS puro minimalista (paleta branco e azul)

### Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.0.x
- **Build:** Apache Maven (Maven Wrapper)
- **Banco de Dados:** MongoDB Atlas (Spring Data MongoDB)
- **Autenticação:** Validação de usuário e senha (BCrypt + token de sessão)

---

## Arquitetura

O sistema segue uma arquitetura em camadas no Back-end (**Controller → Service → Repository → Model**) integrada a um Front-end SPA em **React + Vite** e persistência em **MongoDB Atlas**.

- [Diagrama de Casos de Uso](./docs/diagrama-casos-de-uso.md)
- [Diagrama de Classes](./docs/diagrama-classes.md)

---

## Instalação e Execução

*(Será detalhada após a criação dos projetos Back-end e Front-end nos próximos commits.)*

---

## Estrutura de Pastas

```text
.
├── docs/
│   └── diagrama-casos-de-uso.md
├── backend/       # (Commit 2) Projeto Spring Boot 4.0.x + Java 25
├── frontend/      # (Commit 4) Projeto React + Vite
├── .gitignore
└── README.md
```

---

## Autores

- **Keven Lino** — Engenharia de Software, PUC Minas

---

## Agradecimentos

- **Engenharia de Software PUC Minas** — Pelo apoio institucional e estrutura acadêmica.
- **Prof. Dr. João Paulo Carneiro Aramuni** — Pelos ensinamentos na disciplina de Desenvolvimento e Integração de Aplicações Web (DIAW).

---

## Licença

Este projeto é distribuído sob a Licença MIT.
