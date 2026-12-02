package br.pucminas.diaw.matriculas.config;

import br.pucminas.diaw.matriculas.model.Aluno;
import br.pucminas.diaw.matriculas.model.CurriculoSemestral;
import br.pucminas.diaw.matriculas.model.Curso;
import br.pucminas.diaw.matriculas.model.Disciplina;
import br.pucminas.diaw.matriculas.model.Professor;
import br.pucminas.diaw.matriculas.model.Secretaria;
import br.pucminas.diaw.matriculas.model.TipoDisciplina;
import br.pucminas.diaw.matriculas.repository.CurriculoSemestralRepository;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import br.pucminas.diaw.matriculas.security.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seeder.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoSemestralRepository curriculoRepository;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository,
            CurriculoSemestralRepository curriculoRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
    }

    @Override
    public void run(String... args) {
        try {
            if (usuarioRepository.count() > 0) {
                return;
            }

            String senhaPadrao = PasswordUtil.gerarHash("123456");

            usuarioRepository.save(new Secretaria("Secretaria Acadêmica", "sec", senhaPadrao, "Registro Escolar"));
            Professor prof1 = usuarioRepository.save(new Professor("Prof. João Aramuni", "prof.joao", senhaPadrao, "Engenharia de Software"));
            Professor prof2 = usuarioRepository.save(new Professor("Profa. Mariana Alves", "prof.mariana", senhaPadrao, "Ciência da Computação"));

            Curso curso = cursoRepository.save(new Curso("Engenharia de Software", 240));

            usuarioRepository.save(new Aluno("Keven Lino", "aluno.keven", senhaPadrao, "2026001", curso.getId()));
            usuarioRepository.save(new Aluno("Ana Clara", "aluno.ana", senhaPadrao, "2026002", curso.getId()));
            usuarioRepository.save(new Aluno("Lucas Mendes", "aluno.lucas", senhaPadrao, "2026003", curso.getId()));

            String semestre = "2026/2";
            List<Disciplina> disciplinas = disciplinaRepository.saveAll(List.of(
                    new Disciplina("ESW01", "Desenvolvimento de Aplicações Web", 4, TipoDisciplina.OBRIGATORIA, curso.getId(), prof1.getId(), semestre),
                    new Disciplina("ESW02", "Arquitetura de Software", 4, TipoDisciplina.OBRIGATORIA, curso.getId(), prof1.getId(), semestre),
                    new Disciplina("ESW03", "Banco de Dados NoSQL", 4, TipoDisciplina.OBRIGATORIA, curso.getId(), prof2.getId(), semestre),
                    new Disciplina("ESW04", "Engenharia de Requisitos", 4, TipoDisciplina.OBRIGATORIA, curso.getId(), prof2.getId(), semestre),
                    new Disciplina("ESW05", "Testes Automatizados", 4, TipoDisciplina.OBRIGATORIA, curso.getId(), prof1.getId(), semestre),
                    new Disciplina("OPT01", "Computação em Nuvem", 2, TipoDisciplina.OPTATIVA, curso.getId(), prof2.getId(), semestre),
                    new Disciplina("OPT02", "Experiência do Usuário", 2, TipoDisciplina.OPTATIVA, curso.getId(), prof1.getId(), semestre),
                    new Disciplina("OPT03", "Tópicos em Segurança", 2, TipoDisciplina.OPTATIVA, curso.getId(), prof2.getId(), semestre)
            ));

            List<String> disciplinaIds = disciplinas.stream().map(Disciplina::getId).toList();
            curso.setDisciplinaIds(disciplinaIds);
            cursoRepository.save(curso);

            CurriculoSemestral curriculo = new CurriculoSemestral(semestre, true);
            curriculo.setDisciplinaIds(disciplinaIds);
            curriculoRepository.save(curriculo);

            log.info("Dados iniciais de demonstração criados para o semestre {}.", semestre);
        } catch (Exception ex) {
            log.warn("Banco de dados indisponível no startup; seed inicial ignorado ({}).", ex.getMessage());
        }
    }
}
