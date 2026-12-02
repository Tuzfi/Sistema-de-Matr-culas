# Diagrama de Arquitetura

O sistema adota uma arquitetura **Cliente-Servidor desacoplada** com Front-end SPA (**React + Vite**), API REST em camadas (**Spring Boot 4.0.10 / Java 25**) e persistência orientada a documentos no **MongoDB Atlas**.

## Visão Geral (Macro)

```mermaid
flowchart TB
    subgraph Client["Camada de Apresentação (Front-end)"]
        UI["React + Vite SPA\n(Login, Aluno, Professor, Secretaria)"]
        HTTP["HTTP Client (fetch + Bearer Token)"]
        UI --> HTTP
    end

    subgraph API["Back-end REST — Spring Boot 4.0.10 (Java 25)"]
        Controllers["Controllers REST\n(Auth, Secretaria, Matricula, Professor)"]
        Security["Autenticação & Perfis\n(AuthService + PasswordUtil PBKDF2)"]
        Services["Camada de Serviço / Regras de Negócio\n(SecretariaService, MatriculaService, ProfessorService)"]
        Cobranca["SistemaCobrancasService\n(Notificação de Cobrança)"]
        Repositories["Spring Data MongoDB\n(Repositories)"]

        Controllers --> Security
        Controllers --> Services
        Services --> Cobranca
        Services --> Repositories
        Cobranca --> Repositories
        Security --> Repositories
    end

    subgraph DB["Persistência em Nuvem"]
        Mongo[("MongoDB Atlas\nusuarios | cursos | disciplinas\ncurriculos | matriculas | notificacoes_cobranca")]
    end

    HTTP -->|"JSON / REST (/api/**)"| Controllers
    Repositories -->|"Spring Data / Driver MongoDB"| Mongo
```

## Decisões Arquiteturais

- **Separação Front-end / Back-end:** Permite evolução independente da interface e da API REST.
- **Camada de Serviço dedicada:** Concentra as regras de negócio (limites de 4 obrigatórias e 2 optativas, teto de 60 alunos, mínimo de 3 ao encerrar período, notificação de cobrança) desacopladas dos controllers HTTP, facilitando testes unitários sem dependência do banco.
- **DTOs (Java Records):** Evitam exposição de campos sensíveis (`senhaHash`) nas respostas JSON e agregam informações úteis (nome do curso, nome do professor, matrícula).
- **Tratamento global de erros:** `GlobalExceptionHandler` converte violações de regra de negócio (`RegraNegocioException`) e validações (`@Valid`) em respostas JSON padronizadas com status HTTP adequados (`400`, `401`, `403`, `404`).
