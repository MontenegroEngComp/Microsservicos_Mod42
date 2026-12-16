package br.com.rpires.cliente.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.rpires.cliente.domain.Cliente;

public interface IClienteRepository extends MongoRepository<Cliente, String> {

    Optional<Cliente> findByCpf(String cpf);
}
