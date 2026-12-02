package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.model.PerfilUsuario;
import br.pucminas.diaw.matriculas.model.StatusDisciplina;
import br.pucminas.diaw.matriculas.model.StatusMatricula;
import br.pucminas.diaw.matriculas.model.TipoDisciplina;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public final class AcademicoDtos {

    private AcademicoDtos() {
    }

    public record CriarCursoRequest(
            @NotBlank(message = "Nome do curso é obrigatório.") String nome,
            @Min(value = 1, message = "Créditos devem ser positivos.") int creditos
    ) {}

    public record CriarDisciplinaRequest(
            @NotBlank(message = "Código é obrigatório.") String codigo,
            @NotBlank(message = "Nome da disciplina é obrigatório.") String nome,
            @Min(value = 1, message = "Créditos devem ser positivos.") int creditos,
            @NotNull(message = "Tipo da disciplina é obrigatório.") TipoDisciplina tipo,
            @NotBlank(message = "Curso é obrigatório.") String cursoId,
            @NotBlank(message = "Professor é obrigatório.") String professorId,
            @NotBlank(message = "Semestre é obrigatório.") String semestre
    ) {}

    public record CadastrarProfessorRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "Login é obrigatório.") String login,
            @NotBlank(message = "Senha é obrigatória.") String senha,
            @NotBlank(message = "Departamento é obrigatório.") String departamento
    ) {}

    public record CadastrarAlunoRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "Login é obrigatório.") String login,
            @NotBlank(message = "Senha é obrigatória.") String senha,
            @NotBlank(message = "Número de matrícula é obrigatório.") String matricula,
            @NotBlank(message = "Curso é obrigatório.") String cursoId
    ) {}

    public record AtualizarUsuarioRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            String departamento,
            String matricula,
            String cursoId
    ) {}

    public record GerarCurriculoRequest(
            @NotBlank(message = "Semestre é obrigatório.") String semestre,
            List<String> disciplinaIds
    ) {}

    public record MatricularRequest(
            @NotBlank(message = "Disciplina é obrigatória.") String disciplinaId,
            @NotBlank(message = "Semestre é obrigatório.") String semestre
    ) {}

    public record UsuarioResumoDto(
            String id,
            String nome,
            String login,
            PerfilUsuario perfil,
            String matricula,
            String cursoId,
            String departamento
    ) {}

    public record DisciplinaDetalheDto(
            String id,
            String codigo,
            String nome,
            int creditos,
            TipoDisciplina tipo,
            StatusDisciplina status,
            String cursoId,
            String cursoNome,
            String professorId,
            String professorNome,
            String semestre,
            int totalInscritos,
            int maxAlunos
    ) {}

    public record MatriculaDetalheDto(
            String id,
            String disciplinaId,
            String codigoDisciplina,
            String nomeDisciplina,
            String semestre,
            TipoDisciplina tipo,
            StatusMatricula status,
            LocalDateTime dataMatricula
    ) {}
}
