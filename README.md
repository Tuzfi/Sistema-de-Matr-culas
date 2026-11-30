# Sistema de MatrÃ­culas UniversitÃ¡rias

> Sistema web para gerenciamento de matrÃ­culas acadÃªmicas, currÃ­culos semestrais, turmas e notificaÃ§Ãµes de cobranÃ§a â€” LaboratÃ³rio 03 (DIAW - Engenharia de Software, PUC Minas).

---

## Status do Projeto

![Java](https://img.shields.io/badge/Java-25-1E40AF?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.x-1E40AF?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-1E40AF?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-1E40AF?style=for-the-badge&logo=react&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-1E40AF?style=for-the-badge&logo=mongodb&logoColor=white)

---

## Ãndice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Modelo de AnÃ¡lise â€” Casos de Uso](#modelo-de-anÃ¡lise--casos-de-uso)
- [HistÃ³rias de UsuÃ¡rio](#histÃ³rias-de-usuÃ¡rio)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [InstalaÃ§Ã£o e ExecuÃ§Ã£o](#instalaÃ§Ã£o-e-execuÃ§Ã£o)
- [Estrutura de Pastas](#estrutura-de-pastas)
- [Autores](#autores)
- [Agradecimentos](#agradecimentos)
- [LicenÃ§a](#licenÃ§a)

---

## Sobre o Projeto

O **Sistema de MatrÃ­culas UniversitÃ¡rias** informatiza o processo semestral de inscriÃ§Ã£o de alunos em disciplinas, geraÃ§Ã£o de currÃ­culos pela secretaria e acompanhamento de turmas pelos professores.

- **MotivaÃ§Ã£o:** Substituir controles manuais de matrÃ­cula por um fluxo centralizado com validaÃ§Ã£o automÃ¡tica de vagas, limites de disciplinas e status de turmas.
- **Problema resolvido:** Garante o cumprimento das regras acadÃªmicas (mÃ¡ximo de 4 obrigatÃ³rias e 2 optativas, teto de 60 alunos por disciplina, mÃ­nimo de 3 alunos para ativaÃ§Ã£o ao fim do perÃ­odo) e notifica automaticamente o sistema de cobranÃ§as apÃ³s a inscriÃ§Ã£o do aluno.
- **Contexto:** Projeto acadÃªmico da disciplina **DIAW** (Desenvolvimento e IntegraÃ§Ã£o de AplicaÃ§Ãµes Web) â€” Engenharia de Software, PUC Minas, ministrada pelo Prof. JoÃ£o Paulo Carneiro Aramuni.

---

## Funcionalidades Principais

- **AutenticaÃ§Ã£o ObrigatÃ³ria:** Login com usuÃ¡rio e senha para os trÃªs perfis (`ALUNO`, `PROFESSOR`, `SECRETARIA`).
- **GestÃ£o AcadÃªmica (Secretaria):** Cadastro de cursos, disciplinas, professores, alunos, geraÃ§Ã£o do currÃ­culo semestral e abertura/encerramento do perÃ­odo de matrÃ­culas.
- **MatrÃ­cula e Cancelamento (Aluno):** SeleÃ§Ã£o de atÃ© 4 disciplinas obrigatÃ³rias (1Âª opÃ§Ã£o) e atÃ© 2 optativas (alternativas) durante o perÃ­odo aberto, com cancelamento permitido.
- **Controle de Vagas e Turmas:** Bloqueio automÃ¡tico ao atingir 60 alunos e cancelamento de disciplinas com menos de 3 inscritos ao encerrar o perÃ­odo.
- **Consulta de Turmas (Professor):** VisualizaÃ§Ã£o dos alunos matriculados em cada disciplina sob sua responsabilidade.
- **NotificaÃ§Ã£o de CobranÃ§a:** Registro de notificaÃ§Ã£o ao sistema de cobranÃ§as sempre que o aluno efetiva sua inscriÃ§Ã£o no semestre.

---

## Modelo de AnÃ¡lise â€” Casos de Uso

Diagrama detalhado tambÃ©m disponÃ­vel em [`docs/diagrama-casos-de-uso.md`](./docs/diagrama-casos-de-uso.md).

```mermaid
flowchart LR
    Usuario(["UsuÃ¡rio"])
    Aluno(["Aluno"])
    Professor(["Professor"])
    Secretaria(["Secretaria"])
    Cobranca(["Sistema de CobranÃ§as"])

    Aluno --> Usuario
    Professor --> Usuario
    Secretaria --> Usuario

    subgraph Sistema["Sistema de MatrÃ­culas UniversitÃ¡rias"]
        UC01["UC01 - Realizar Login"]
        UC02["UC02 - Matricular-se em Disciplinas"]
        UC03["UC03 - Cancelar MatrÃ­cula"]
        UC04["UC04 - Consultar Minhas MatrÃ­culas"]
        UC05["UC05 - Notificar Sistema de CobranÃ§as"]
        UC06["UC06 - Consultar Alunos por Disciplina"]
        UC07["UC07 - Gerenciar Cursos"]
        UC08["UC08 - Gerenciar Disciplinas e CurrÃ­culo"]
        UC09["UC09 - Gerenciar Professores e Alunos"]
        UC10["UC10 - Gerenciar PerÃ­odo de MatrÃ­culas"]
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

## HistÃ³rias de UsuÃ¡rio

### Ã‰pico 1 â€” AutenticaÃ§Ã£o e Acesso

- **US01 â€” Login no Sistema**  
  **Como** usuÃ¡rio (Aluno, Professor ou Secretaria),  
  **quero** autenticar-me com meu usuÃ¡rio e senha,  
  **para** acessar apenas as funcionalidades correspondentes ao meu perfil.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - O sistema deve validar usuÃ¡rio e senha armazenados no banco.
  - Credenciais invÃ¡lidas devem retornar mensagem clara de erro sem liberar acesso.
  - UsuÃ¡rios autenticados sÃ£o direcionados Ã  visÃ£o do seu perfil.

---

### Ã‰pico 2 â€” GestÃ£o AcadÃªmica (Secretaria)

- **US02 â€” Gerenciar Cursos**  
  **Como** membro da Secretaria,  
  **quero** cadastrar e listar cursos com nome e nÃºmero de crÃ©ditos,  
  **para** estruturar a oferta acadÃªmica da universidade.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - Todo curso possui nome e quantidade de crÃ©ditos positiva.

- **US03 â€” Gerenciar Disciplinas e CurrÃ­culo Semestral**  
  **Como** membro da Secretaria,  
  **quero** criar disciplinas vinculadas a um curso e a um professor, definindo se sÃ£o obrigatÃ³rias ou optativas no currÃ­culo do semestre,  
  **para** disponibilizÃ¡-las no perÃ­odo de matrÃ­culas.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - Cada disciplina inicia com limite mÃ¡ximo de 60 vagas.
  - A disciplina Ã© vinculada a um curso e a um professor responsÃ¡vel.

- **US04 â€” Gerenciar Professores e Alunos**  
  **Como** membro da Secretaria,  
  **quero** cadastrar professores e alunos com suas credenciais de acesso,  
  **para** que possam utilizar o sistema de matrÃ­culas.

- **US05 â€” Abrir e Encerrar PerÃ­odo de MatrÃ­culas**  
  **Como** membro da Secretaria,  
  **quero** abrir e encerrar o perÃ­odo de matrÃ­culas do semestre,  
  **para** controlar quando alunos podem se matricular ou cancelar e consolidar as turmas ativas.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - Alunos sÃ³ podem se matricular ou cancelar enquanto o perÃ­odo estiver aberto.
  - Ao encerrar o perÃ­odo, disciplinas com **menos de 3 alunos** sÃ£o marcadas como **CANCELADA**.
  - Disciplinas com **3 ou mais alunos** permanecem **ATIVA** para o semestre seguinte.

---

### Ã‰pico 3 â€” MatrÃ­culas (Aluno)

- **US06 â€” Matricular-se em Disciplinas**  
  **Como** Aluno,  
  **quero** me matricular em atÃ© 4 disciplinas obrigatÃ³rias (1Âª opÃ§Ã£o) e atÃ© 2 optativas (alternativas) durante o perÃ­odo de matrÃ­culas,  
  **para** cursar as matÃ©rias do meu semestre.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - NÃ£o permitir mais de 4 disciplinas obrigatÃ³rias nem mais de 2 optativas por semestre.
  - NÃ£o permitir matrÃ­cula em disciplina que jÃ¡ atingiu **60 alunos** (inscriÃ§Ãµes encerradas).
  - NÃ£o permitir matrÃ­cula duplicada na mesma disciplina.
  - SÃ³ permitir matrÃ­cula quando o perÃ­odo de matrÃ­culas estiver aberto.

- **US07 â€” Cancelar MatrÃ­cula**  
  **Como** Aluno,  
  **quero** cancelar uma matrÃ­cula realizada anteriormente enquanto o perÃ­odo estiver aberto,  
  **para** ajustar minha grade antes do fechamento do semestre.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - SÃ³ Ã© possÃ­vel cancelar com o perÃ­odo de matrÃ­culas aberto.
  - A vaga Ã© liberada imediatamente na disciplina.

- **US08 â€” NotificaÃ§Ã£o ao Sistema de CobranÃ§as**  
  **Como** Sistema de MatrÃ­culas,  
  **quero** notificar o sistema de cobranÃ§as quando um aluno se inscreve no semestre,  
  **para** que o aluno seja cobrado pelas disciplinas matriculadas.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - Toda inscriÃ§Ã£o/atualizaÃ§Ã£o de matrÃ­cula no semestre gera um registro de notificaÃ§Ã£o para o sistema de cobranÃ§as contendo aluno, semestre e lista de disciplinas.

---

### Ã‰pico 4 â€” Acompanhamento Docente (Professor)

- **US09 â€” Consultar Alunos Matriculados**  
  **Como** Professor,  
  **quero** visualizar as disciplinas que ministro e a lista de alunos matriculados em cada uma,  
  **para** acompanhar a composiÃ§Ã£o das minhas turmas.  
  **CritÃ©rios de AceitaÃ§Ã£o:**
  - O professor visualiza suas disciplinas, quantidade de inscritos, status da turma e nomes dos alunos matriculados.

---

## Tecnologias Utilizadas

### Front-end
- **Biblioteca:** React
- **Build Tool:** Vite
- **EstilizaÃ§Ã£o:** CSS puro minimalista (paleta branco e azul)

### Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.0.x
- **Build:** Apache Maven (Maven Wrapper)
- **Banco de Dados:** MongoDB Atlas (Spring Data MongoDB)
- **AutenticaÃ§Ã£o:** ValidaÃ§Ã£o de usuÃ¡rio e senha (BCrypt + token de sessÃ£o)

---

## Arquitetura

O sistema segue uma arquitetura em camadas no Back-end (**Controller â†’ Service â†’ Repository â†’ Model**) integrada a um Front-end SPA em **React + Vite** e persistÃªncia em **MongoDB Atlas**.

- [Diagrama de Casos de Uso](./docs/diagrama-casos-de-uso.md)
- [Diagrama de Classes](./docs/diagrama-classes.md)

---

## InstalaÃ§Ã£o e ExecuÃ§Ã£o

*(SerÃ¡ detalhada apÃ³s a criaÃ§Ã£o dos projetos Back-end e Front-end nos prÃ³ximos commits.)*

---

## Estrutura de Pastas

```text
.
â”œâ”€â”€ docs/
â”‚   â””â”€â”€ diagrama-casos-de-uso.md
â”œâ”€â”€ backend/       # (Commit 2) Projeto Spring Boot 4.0.x + Java 25
â”œâ”€â”€ frontend/      # (Commit 4) Projeto React + Vite
â”œâ”€â”€ .gitignore
â””â”€â”€ README.md
```

---

## Autores

- **Keven Lino** â€” Engenharia de Software, PUC Minas

---

## Agradecimentos

- **Engenharia de Software PUC Minas** â€” Pelo apoio institucional e estrutura acadÃªmica.
- **Prof. Dr. JoÃ£o Paulo Carneiro Aramuni** â€” Pelos ensinamentos na disciplina de Desenvolvimento e IntegraÃ§Ã£o de AplicaÃ§Ãµes Web (DIAW).

---

## LicenÃ§a

Este projeto Ã© distribuÃ­do sob a LicenÃ§a MIT.
