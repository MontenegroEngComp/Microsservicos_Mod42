package br.com.rpires.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.com.rpires.cliente.domain.Cliente;
import br.com.rpires.cliente.exception.NaoEncontradoException;
import br.com.rpires.cliente.repository.IClienteRepository;
import br.com.rpires.cliente.service.ClienteService;

class ClienteServiceTest {

    private final IClienteRepository repository = mock(IClienteRepository.class);
    private final ClienteService service = new ClienteService(repository);

    @Test
    void atualizaClienteExistente() {
        Cliente novo = Cliente.builder().nome("Ana Maria").build();
        when(repository.findById("1")).thenReturn(Optional.of(new Cliente()));
        when(repository.save(novo)).thenReturn(novo);

        assertEquals("1", service.atualizar("1", novo).getId());
    }

    @Test
    void naoAtualizaClienteInexistente() {
        when(repository.findById("9")).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> service.atualizar("9", new Cliente()));
        verify(repository, never()).save(any());
    }
}
