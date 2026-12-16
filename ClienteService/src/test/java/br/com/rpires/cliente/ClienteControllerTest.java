package br.com.rpires.cliente;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.rpires.cliente.controller.ClienteController;
import br.com.rpires.cliente.domain.Cliente;
import br.com.rpires.cliente.exception.NaoEncontradoException;
import br.com.rpires.cliente.service.ClienteService;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    private static final String JSON = """
            {"nome": "Ana", "cpf": "12345678909", "email": "%s",
             "telefone": "11999990000", "cidade": "São Paulo", "estado": "SP"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClienteService service;

    @Test
    void cadastraCliente() throws Exception {
        when(service.cadastrar(any())).thenReturn(Cliente.builder().id("1").nome("Ana").build());

        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("ana@teste.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @ParameterizedTest
    @CsvSource({
            "cpf, 12345678909, 12345678900",
            "cpf, 12345678909, 123.456.789-09",
            "telefone, 11999990000, abc",
            "telefone, 11999990000, 999990000",
            "estado, SP, ??",
            "estado, SP, sp",
            "nome, Ana, ' '"
    })
    void recusaCampoInvalido(String campo, String certo, String errado) throws Exception {
        String json = JSON.formatted("ana@teste.com").replace('"' + certo + '"', '"' + errado + '"');

        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.length()").value(1))
                .andExpect(jsonPath("$.campos." + campo).exists());
        verifyNoInteractions(service);
    }

    @Test
    void respondeConflitoParaCadastroRepetido() throws Exception {
        when(service.cadastrar(any())).thenThrow(new DuplicateKeyException("cpf"));

        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("ana@teste.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void recusaEmailInvalido() throws Exception {
        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("ana")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void respondeEmPortugues() throws Exception {
        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON)
                .header("Accept-Language", "en")
                .content(JSON.formatted("ana")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").value("deve ser um endereço de e-mail bem formado"));
    }

    @Test
    void explicaOJsonInvalido() throws Exception {
        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("O corpo da requisição está vazio ou não é um JSON válido"));
    }

    @Test
    void respondeNaoEncontrado() throws Exception {
        when(service.buscarPorId("9")).thenThrow(new NaoEncontradoException("Cliente não encontrado"));

        mvc.perform(get("/cliente/9")).andExpect(status().isNotFound());
    }
}
