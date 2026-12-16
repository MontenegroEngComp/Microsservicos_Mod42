package br.com.rpires.cliente.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.rpires.cliente.domain.Cliente;
import br.com.rpires.cliente.exception.NaoEncontradoException;
import br.com.rpires.cliente.repository.IClienteRepository;

@Service
public class ClienteService {

    private final IClienteRepository repository;

    public ClienteService(IClienteRepository repository) {
        this.repository = repository;
    }

    public Page<Cliente> buscar(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Cliente buscarPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado: id " + id));
    }

    public Cliente buscarPorCpf(String cpf) {
        return repository.findByCpf(cpf)
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado: CPF " + cpf));
    }

    public Cliente cadastrar(Cliente cliente) {
        return repository.insert(cliente);
    }

    public Cliente atualizar(String id, Cliente cliente) {
        // Sem esta busca, o save cadastraria um cliente que não existe.
        buscarPorId(id);
        cliente.setId(id);
        return repository.save(cliente);
    }

    public void remover(String id) {
        buscarPorId(id);
        repository.deleteById(id);
    }
}
