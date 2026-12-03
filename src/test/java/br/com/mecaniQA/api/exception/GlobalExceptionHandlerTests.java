package br.com.mecaniQA.api.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTests {

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ControllerDeTeste())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveRetornarBadRequestParaDadosInvalidos() throws Exception {
        mockMvc.perform(get("/teste/dados-invalidos"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos para o teste"))
                .andExpect(jsonPath("$.caminho").value("/teste/dados-invalidos"));
    }

    @Test
    void deveRetornarNotFoundParaRecursoNaoEncontrado() throws Exception {
        mockMvc.perform(get("/teste/recurso-nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Recurso não encontrado para o teste"));
    }

    @Test
    void deveRetornarConflictParaViolacaoDeIntegridade() throws Exception {
        mockMvc.perform(get("/teste/conflito"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem")
                        .value("A operação viola uma regra de integridade dos dados."));
    }

    @RestController
    static class ControllerDeTeste {

        @GetMapping("/teste/dados-invalidos")
        void dadosInvalidos() {
            throw new DadosInvalidosException("Dados inválidos para o teste");
        }

        @GetMapping("/teste/recurso-nao-encontrado")
        void recursoNaoEncontrado() {
            throw new RecursoNaoEncontradoException("Recurso não encontrado para o teste");
        }

        @GetMapping("/teste/conflito")
        void conflito() {
            throw new DataIntegrityViolationException("Conflito para o teste");
        }
    }
}
