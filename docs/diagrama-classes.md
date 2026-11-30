# Projeto Estrutural â€” Diagrama de Classes

Diagrama de classes do **Sistema de MatrÃ­culas UniversitÃ¡rias**, alinhado ao modelo de domÃ­nio e aos pacotes do back-end Spring Boot.

```mermaid
classDiagram
    class PerfilUsuario {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class TipoDisciplina {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
        ENCERRADA
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }

    class Usuario {
        -String id
        -String nome
        -String login
        -String senhaHash
        -PerfilUsuario perfil
        +validarPerfil(PerfilUsuario) boolean
    }

    class Aluno {
        -String matricula
        -String cursoId
    }

    class Professor {
        -String departamento
    }

    class Secretaria {
        -String setor
    }

    class Curso {
        -String id
        -String nome
        -int creditos
        -List~String~ disciplinaIds
        +adicionarDisciplina(String disciplinaId) void
    }

    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -TipoDisciplina tipo
        -StatusDisciplina status
        -String cursoId
        -String professorId
        -String semestre
        -int maxAlunos
        -List~String~ alunosIds
        +temVaga() boolean
        +inscreverAluno(String alunoId) void
        +removerAluno(String alunoId) void
        +avaliarAtivacaoAoEncerrar() void
    }

    class CurriculoSemestral {
        -String id
        -String semestre
        -boolean periodoAberto
        -List~String~ disciplinaIds
        +abrirPeriodo() void
        +encerrarPeriodo() void
    }

    class Matricula {
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoDisciplina tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        +cancelar() void
    }

    class NotificacaoCobranca {
        -String id
        -String alunoId
        -String semestre
        -List~String~ disciplinasIds
        -LocalDateTime dataNotificacao
        -String mensagem
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario --> PerfilUsuario

    Curso "1" o-- "*" Disciplina : compÃµe
    Professor "1" --> "*" Disciplina : ministra
    Disciplina --> TipoDisciplina
    Disciplina --> StatusDisciplina

    CurriculoSemestral "1" o-- "*" Disciplina : oferta
    Aluno "1" --> "*" Matricula : realiza
    Disciplina "1" --> "*" Matricula : recebe
    Matricula --> TipoDisciplina
    Matricula --> StatusMatricula
    Aluno "1" --> "*" NotificacaoCobranca : gera

    class AuthService {
        +login(String login, String senha) LoginResponse
        +validarSessao(String authHeader) Usuario
        +exigirPerfil(String authHeader, PerfilUsuario... perfis) Usuario
        +logout(String authHeader) void
    }

    class MatriculaService {
        +matricularAluno(String alunoId, String disciplinaId, String semestre) Matricula
        +cancelarMatricula(String alunoId, String matriculaId) void
        +listarMatriculasAluno(String alunoId, String semestre) List~MatriculaDetalheDto~
    }

    class SecretariaService {
        +criarCurso(Curso curso) Curso
        +criarDisciplina(Disciplina disciplina) Disciplina
        +gerarCurriculoSemestral(String semestre, List~String~ ids) CurriculoSemestral
        +abrirPeriodoMatricula(String semestre) CurriculoSemestral
        +encerrarPeriodoMatricula(String semestre) CurriculoSemestral
    }

    class ProfessorService {
        +listarDisciplinasProfessor(String professorId) List~DisciplinaDetalheDto~
        +listarAlunosDaDisciplina(String professorId, String disciplinaId) List~UsuarioResumoDto~
    }

    class SistemaCobrancasService {
        +notificarInscricao(String alunoId, String semestre, List~String~ ids) NotificacaoCobranca
        +listarPorAluno(String alunoId) List~NotificacaoCobranca~
    }

    MatriculaService --> SistemaCobrancasService : notifica
```
