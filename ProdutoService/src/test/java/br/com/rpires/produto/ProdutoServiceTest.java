package br.com.rpires.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.com.rpires.produto.domain.Produto;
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
    void inativaSemApagar() {
        Produto produto = Produto.builder().codigo("A1").status(Produto.Status.ATIVO).build();
        when(repository.findByCodigo("A1")).thenReturn(Optional.of(produto));
        when(repository.save(produto)).thenReturn(produto);

        assertEquals(Produto.Status.INATIVO, service.inativar("A1").getStatus());
        verify(repository, never()).delete(any());
    }
}
