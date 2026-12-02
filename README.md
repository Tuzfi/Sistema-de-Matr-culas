# Sistema de Matrículas Universitárias

> Sistema web para gerenciamento de matrículas acadêmicas, currículos semestrais, turmas e notificações de cobrança — Laboratório 03 (DIAW - Engenharia de Software, PUC Minas).

---

## Status do Projeto

![Java](https://img.shields.io/badge/Java-25-1D4ED8?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-1D4ED8?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-1D4ED8?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-1D4ED8?style=for-the-badge&logo=react&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-1D4ED8?style=for-the-badge&logo=mongodb&logoColor=white)

---

## Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Modelo de Análise — Casos de Uso](#modelo-de-análise--casos-de-uso)
- [Histórias de Usuário](#histórias-de-usuário)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura e Evolução da Modelagem](#arquitetura-e-evolução-da-modelagem)
- [Instalação e Execução](#instalação-e-execução)
- [Estrutura de Pastas](#estrutura-de-pastas)
- [Demonstração da API](#demonstração-da-api)
- [Testes](#testes)
- [Documentações Utilizadas](#documentações-utilizadas)
- [Autores](#autores)
- [Agradecimentos](#agradecimentos)
- [Licença](#licença)

---

## Sobre o Projeto

O **Sistema de Matrículas Universitárias** informatiza o processo semestral de inscrição de alunos em disciplinas, geração de currículos pela secretaria e acompanhamento de turmas pelos professores.

- **Motivação:** Substituir controles manuais de matrícula por um fluxo centralizado com validação automática de vagas, limites de disciplinas e status de turmas.
- **Problema resolvido:** Garante o cumprimento das regras acadêmicas (máximo de 4 disciplinas obrigatórias e 2 optativas, teto de 60 alunos por disciplina, mínimo de 3 alunos para ativação ao final do período) e notifica automaticamente o sistema de cobranças após a inscrição do aluno.
- **Contexto:** Laboratório 03 da disciplina **DIAW** (Desenvolvimento e Integração de Aplicações Web) — Engenharia de Software, PUC Minas, ministrada pelo Prof. João Paulo Carneiro Aramuni.

---

## Funcionalidades Principais

- **Autenticação Obrigatória:** Login com usuário e senha para os três perfis (`ALUNO`, `PROFESSOR`, `SECRETARIA`) com hash seguro (`PBKDF2WithHmacSHA256`) e validação de sessão por token.
- **Gestão Acadêmica Completa (Secretaria):** CRUD completo de cursos, disciplinas, professores e alunos, geração de currículos por semestre, consulta de cobranças e abertura/encerramento do período de matrículas.
- **Matrícula e Cancelamento (Aluno):** Seleção de até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas (alternativas) durante o período aberto, com cancelamento imediato e liberação de vaga.
- **Controle Automático de Turmas:** Encerramento das inscrições ao atingir 60 alunos; ao encerrar o período de matrículas, disciplinas com menos de 3 inscritos são marcadas como `CANCELADA` e com 3 ou mais ficam `ATIVA`.
- **Consulta de Turmas (Professor):** Listagem das disciplinas ministradas e visualização dos alunos matriculados (matrícula, nome e login).
- **Notificação ao Sistema de Cobranças:** Registro automático de cobrança no banco com disciplinas e total de créditos sempre que o aluno se inscreve ou altera sua matrícula no semestre.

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
  - O sistema valida usuário e senha com hash armazenado no banco.
  - Credenciais inválidas retornam erro `401 Unauthorized` sem liberar acesso.
  - Rotas restritas validam o perfil do usuário (`403 Forbidden` em caso de perfil não autorizado).

### Épico 2 — Gestão Acadêmica (Secretaria)

- **US02 — Gerenciar Cursos**  
  **Como** membro da Secretaria,  
  **quero** cadastrar, listar, editar e excluir cursos com nome e número de créditos,  
  **para** estruturar a oferta acadêmica da universidade.

- **US03 — Gerenciar Disciplinas e Currículo Semestral**  
  **Como** membro da Secretaria,  
  **quero** gerar currículos por semestre e manter disciplinas (criar, listar, editar e excluir) vinculadas a um curso e a um professor, definindo se são obrigatórias ou optativas,  
  **para** disponibilizá-las no período de matrículas.

- **US04 — Gerenciar Professores e Alunos**  
  **Como** membro da Secretaria,  
  **quero** manter (cadastrar, listar, editar e excluir) professores e alunos com suas credenciais de acesso,  
  **para** que possam utilizar o sistema de matrículas.

- **US05 — Abrir e Encerrar Período de Matrículas**  
  **Como** membro da Secretaria,  
  **quero** abrir e encerrar o período de matrículas do semestre,  
  **para** controlar quando alunos podem se matricular ou cancelar e consolidar as turmas ativas.  
  **Critérios de Aceitação:**
  - Alunos só podem se matricular ou cancelar enquanto o período estiver aberto.
  - Ao encerrar o período, disciplinas com **menos de 3 alunos** são marcadas como **CANCELADA**.
  - Disciplinas com **3 ou mais alunos** permanecem **ATIVA** para o semestre seguinte.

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
  - Toda inscrição ou cancelamento gera um registro de notificação contendo aluno, semestre, disciplinas, total de créditos e data.

### Épico 4 — Acompanhamento Docente (Professor)

- **US09 — Consultar Alunos Matriculados**  
  **Como** Professor,  
  **quero** visualizar as disciplinas que ministro e a lista de alunos matriculados em cada uma,  
  **para** acompanhar a composição das minhas turmas.

---

## Tecnologias Utilizadas

### Front-end
- **Biblioteca:** React 19
- **Build Tool:** Vite 6
- **Estilização:** CSS puro minimalista (paleta branco e azul)

### Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.0.10
- **Build e Dependências:** Apache Maven (Maven Wrapper `./mvnw`)
- **Banco de Dados:** MongoDB Atlas (Spring Data MongoDB)
- **Autenticação:** Validação de usuário e senha com `PBKDF2WithHmacSHA256` (salt aleatório) + token de sessão `Bearer`

---

## Arquitetura e Evolução da Modelagem

O sistema adota uma arquitetura em camadas no Back-end (**Controller → Service → Repository → Model**) integrada a um Front-end SPA em **React + Vite** e persistência em **MongoDB Atlas**.

- [Diagrama de Casos de Uso](./docs/diagrama-casos-de-uso.md)
- [Diagrama de Classes](./docs/diagrama-classes.md)
- [Diagrama de Arquitetura](./docs/diagrama-arquitetura.md)

```mermaid
flowchart LR
    Front["React + Vite\n(Minimalista Branco e Azul)"] -->|"REST JSON + Bearer Token"| Back["Spring Boot 4.0.10\n(Java 25)"]
    Back -->|"Spring Data MongoDB"| Atlas[("MongoDB Atlas")]
    Back -->|"Notificação"| Cobranca["SistemaCobrancasService"]
```

### Evolução entre o Modelo Inicial e a Implementação Final
Durante o desenvolvimento, os modelos iniciais foram refinados para atender adequadamente à implementação:
1. **Segurança e DTOs:** Adicionados `PasswordUtil` (`PBKDF2WithHmacSHA256`) e Java Records (`AcademicoDtos`) para evitar exposição de `senhaHash` nas respostas da API e enriquecer listagens com nome do curso, nome do professor e matrícula do aluno.
2. **Manutenção completa (CRUD):** Expandidos `SecretariaService` e `SecretariaController` com operações de edição e exclusão de cursos, disciplinas, professores e alunos, além de listagem de todos os currículos semestrais.
3. **Cobrança detalhada:** Adicionado `totalCreditos` em `NotificacaoCobranca` para detalhar disciplinas e créditos cobrados no semestre.
4. **Tratamento global de erros:** Criados `RegraNegocioException` e `GlobalExceptionHandler` para padronizar respostas HTTP (`400`, `401`, `403`, `404`).

---

## Instalação e Execução

### Pré-requisitos
- **Java JDK 25**
- **Node.js 18+** e **npm**
- **MongoDB Atlas** (cluster gratuito M0) ou instância MongoDB local

### Variáveis de Ambiente

1. **Back-end (`backend/.env.example`):**

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `SERVER_PORT` | Porta da API Spring Boot | `8080` |
| `MONGODB_URI` | String de conexão do MongoDB Atlas | `mongodb+srv://user:pass@cluster.mongodb.net/sistema_matriculas?retryWrites=true&w=majority` |

2. **Front-end (`frontend/.env.example`):**

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base da API REST | `http://localhost:8080/api` |

### Como Executar

**Terminal 1 — Back-end (Spring Boot):**
```powershell
cd backend
$env:MONGODB_URI="mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/sistema_matriculas?retryWrites=true&w=majority"
.\mvnw.cmd spring-boot:run
```
*(Em Linux/macOS, use `MONGODB_URI="..." ./mvnw spring-boot:run`.)*  
A API estará disponível em **http://localhost:8080**.

**Terminal 2 — Front-end (React + Vite):**
```powershell
cd frontend
npm install
npm run dev
```
O Front-end estará disponível em **http://localhost:5173**.

### Contas de Demonstração (Seed Inicial)
Ao iniciar com o banco vazio, o `DataSeeder` cria automaticamente o semestre `2026/2` com senha padrão `123456`:
- **Secretaria:** `sec`
- **Professores:** `prof.joao` / `prof.mariana`
- **Alunos:** `aluno.keven` / `aluno.ana` / `aluno.lucas`

---

## Estrutura de Pastas

```text
.
├── docs/
│   ├── diagrama-casos-de-uso.md
│   ├── diagrama-classes.md
│   └── diagrama-arquitetura.md
├── backend/
│   ├── .env.example
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/
│       ├── main/java/br/pucminas/diaw/matriculas/
│       │   ├── config/       # CorsConfig, DataSeeder
│       │   ├── controller/   # Auth, Secretaria, Matricula, Professor
│       │   ├── dto/          # LoginRequest, LoginResponse, AcademicoDtos
│       │   ├── exception/    # RegraNegocioException, GlobalExceptionHandler
│       │   ├── model/        # Entidades MongoDB e Enums
│       │   ├── repository/   # Interfaces MongoRepository
│       │   ├── security/     # PasswordUtil (PBKDF2WithHmacSHA256)
│       │   └── service/      # Regras de negócio e SistemaCobrancasService
│       └── test/java/br/pucminas/diaw/matriculas/
│           ├── SistemaMatriculasApplicationTests.java
│           └── service/
│               ├── AuthServiceTest.java
│               ├── MatriculaServiceTest.java
│               └── SecretariaServiceTest.java
├── frontend/
│   ├── .env.example
│   ├── package.json
│   └── src/
│       ├── api/client.js
│       ├── pages/            # LoginPage, AlunoView, ProfessorView, SecretariaView
│       └── styles/app.css
├── .gitignore
└── README.md
```

---

## Demonstração da API

```bash
# 1. Autenticação (Login)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"aluno.keven","senha":"123456"}'

# 2. Listar disciplinas ofertadas no semestre
curl -X GET "http://localhost:8080/api/secretaria/disciplinas?semestre=2026/2" \
  -H "Authorization: Bearer <TOKEN>"

# 3. Realizar matrícula em disciplina (dispara notificação ao sistema de cobranças)
curl -X POST http://localhost:8080/api/matriculas \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"disciplinaId":"<ID_DISCIPLINA>","semestre":"2026/2"}'
```

---

## Testes

O projeto inclui testes unitários e de carregamento do contexto cobrindo autenticação, limites de matrícula (4 obrigatórias / 2 optativas), teto de 60 vagas, ativação mínima de 3 alunos ao encerrar o período, notificação de cobrança e CRUD da secretaria.

```powershell
cd backend
.\mvnw.cmd test
```

Para validar o build de produção do Front-end:
```powershell
cd frontend
npm run build
```

---

## Documentações Utilizadas

- [Documentação Oficial do Spring Boot](https://docs.spring.io/spring-boot/index.html)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [MongoDB Atlas Documentation](https://www.mongodb.com/docs/atlas/)
- [Documentação Oficial do React](https://react.dev/)
- [Documentação do Vite](https://vite.dev/)
- [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

---

## Autores

| Nome | GitHub | Curso |
| :--- | :--- | :--- |
| **Keven Lino** | [@Tuzfi](https://github.com/Tuzfi) | Engenharia de Software — PUC Minas |

---

## Agradecimentos

- **Engenharia de Software PUC Minas** — Pelo apoio institucional e estrutura acadêmica.
- **Prof. Dr. João Paulo Carneiro Aramuni** — Pelos ensinamentos na disciplina de Desenvolvimento e Integração de Aplicações Web (DIAW).

---

## Licença

Este projeto é distribuído sob a Licença MIT.
