package br.pucminas.diaw.matriculas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "app.seeder.enabled=false")
class SistemaMatriculasApplicationTests {

    @Test
    void contextLoads() {
    }
}
