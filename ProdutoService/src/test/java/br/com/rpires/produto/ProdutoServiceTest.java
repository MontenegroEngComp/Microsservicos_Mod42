package br.com.rpires.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.com.rpires.produto.domain.Produto;
import br.com.rpires.produto.exception.NaoEncontradoException;
import br.com.rpires.produto.repository.IProdutoRepository;
import br.com.rpires.produto.service.ProdutoService;

class ProdutoServiceTest {

    private final IProdutoRepository repository = mock(IProdutoRepository.class);
    private final ProdutoService service = new ProdutoService(repository);

    @Test
    void cadastraComoAtivo() {
        Produto produto = Produto.builder().codigo("A1").build();
        when(repository.insert(produto)).thenReturn(produto);

        assertEquals(Produto.Status.ATIVO, service.cadastrar(produto).getStatus());
    }

    @Test
    void trataOCodigoSemDiferenciarMaiusculas() {
        Produto atual = Produto.builder().id("1").codigo("A1").status(Produto.Status.INATIVO).build();
        when(repository.insert(any(Produto.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(repository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));
        when(repository.findByCodigo("A1")).thenReturn(Optional.of(atual));

        assertEquals("B2", service.cadastrar(Produto.builder().codigo("b2").build()).getCodigo());
        assertEquals("A1", service.buscarPorCodigo("a1").getCodigo());
        assertEquals("A1", service.atualizar("a1", Produto.builder().codigo("a1").build()).getCodigo());
    }

    @Test
    void atualizaMantendoIdEStatus() {
        Produto atual = Produto.builder().id("1").codigo("A1").status(Produto.Status.INATIVO).build();
        Produto novo = Produto.builder().codigo("A1").nome("Caneca nova").build();
        when(repository.findByCodigo("A1")).thenReturn(Optional.of(atual));
        when(repository.save(novo)).thenReturn(novo);

        Produto salvo = service.atualizar("A1", novo);

        assertEquals("1", salvo.getId());
        assertEquals(Produto.Status.INATIVO, salvo.getStatus());
    }

    @Test
    void naoAtualizaProdutoInexistente() {
        when(repository.findByCodigo("ZZ")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.atualizar("ZZ", new Produto()));
        verify(repository, never()).save(any());
    }

    @Test
    void inativaSemApagar() {
        Produto produto = Produto.builder().codigo("A1").status(Produto.Status.ATIVO).build();
        when(repository.findByCodigo("A1")).thenReturn(Optional.of(produto));
        when(repository.save(produto)).thenReturn(produto);

        assertEquals(Produto.Status.INATIVO, service.inativar("A1").getStatus());
        verify(repository, never()).delete(any());
    }
}
