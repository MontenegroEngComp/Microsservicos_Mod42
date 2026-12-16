package br.com.rpires.cliente;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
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

    @Test
    void recusaEmailInvalido() throws Exception {
        mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("ana")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void respondeNaoEncontrado() throws Exception {
        when(service.buscarPorId("9")).thenThrow(new NaoEncontradoException("Cliente não encontrado"));

        mvc.perform(get("/cliente/9")).andExpect(status().isNotFound());
    }
}
