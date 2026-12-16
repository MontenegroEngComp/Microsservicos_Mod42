package br.com.rpires.produto;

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
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.rpires.produto.controller.ProdutoController;
import br.com.rpires.produto.exception.NaoEncontradoException;
import br.com.rpires.produto.service.ProdutoService;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    private static final String JSON = """
            {"codigo": "%s", "nome": "Caneca", "descricao": "Caneca azul", "valor": %s}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProdutoService service;

    @Test
    void cadastraProduto() throws Exception {
        when(service.cadastrar(any())).thenAnswer(chamada -> chamada.getArgument(0));

        mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("A1", "29.90")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("A1"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "0", "-1", "29.999", "12345678901", "1e9999", "null" })
    void recusaValorInvalido(String valor) throws Exception {
        mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("A1", valor)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.valor").exists());
        verifyNoInteractions(service);
    }

    // Um código com barra não poderia ser consultado pelo endereço.
    @ParameterizedTest
    @ValueSource(strings = { "A", "X/1", " A1 ", "12345678901" })
    void recusaCodigoInvalido(String codigo) throws Exception {
        mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted(codigo, "29.90")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.codigo").exists());
        verifyNoInteractions(service);
    }

    @Test
    void respondeEmPortugues() throws Exception {
        mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON)
                .header("Accept-Language", "en")
                .content(JSON.formatted("A1", "29.90").replace("\"Caneca\"", "\"\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("não deve estar em branco"));
    }

    @Test
    void explicaOJsonInvalido() throws Exception {
        mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("O corpo da requisição está vazio ou não é um JSON válido"));
    }

    @Test
    void explicaOStatusInexistente() throws Exception {
        mvc.perform(get("/produto/status/xyz"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O valor \"xyz\" não é aceito em status"));
    }

    @Test
    void respondeNaoEncontrado() throws Exception {
        when(service.buscarPorCodigo("ZZ")).thenThrow(new NaoEncontradoException("Produto não encontrado"));

        mvc.perform(get("/produto/ZZ")).andExpect(status().isNotFound());
    }
}
