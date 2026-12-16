package br.com.rpires.cliente.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.rpires.cliente.domain.Cliente;
import br.com.rpires.cliente.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Busca uma lista paginada de clientes")
    public PagedModel<Cliente> buscar(@ParameterObject Pageable pageable) {
        return new PagedModel<>(service.buscar(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um cliente pelo id")
    public Cliente buscarPorId(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/cpf/{cpf}")
    @Operation(summary = "Busca um cliente pelo CPF")
    public Cliente buscarPorCpf(@PathVariable String cpf) {
        return service.buscarPorCpf(cpf);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um cliente")
    public Cliente cadastrar(@RequestBody @Valid Cliente cliente) {
        return service.cadastrar(cliente);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um cliente")
    public Cliente atualizar(@PathVariable String id, @RequestBody @Valid Cliente cliente) {
        return service.atualizar(id, cliente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove um cliente")
    public void remover(@PathVariable String id) {
        service.remover(id);
    }
}
