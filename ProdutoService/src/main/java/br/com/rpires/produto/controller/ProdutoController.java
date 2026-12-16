package br.com.rpires.produto.controller;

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

import br.com.rpires.produto.domain.Produto;
import br.com.rpires.produto.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/produto")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Busca uma lista paginada de produtos")
    public PagedModel<Produto> buscar(@ParameterObject Pageable pageable) {
        return new PagedModel<>(service.buscar(pageable));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Busca produtos pelo status")
    public PagedModel<Produto> buscarPorStatus(@PathVariable Produto.Status status,
            @ParameterObject Pageable pageable) {
        return new PagedModel<>(service.buscarPorStatus(status, pageable));
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Busca um produto pelo código")
    public Produto buscarPorCodigo(@PathVariable String codigo) {
        return service.buscarPorCodigo(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um produto")
    public Produto cadastrar(@RequestBody @Valid Produto produto) {
        return service.cadastrar(produto);
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Atualiza um produto")
    public Produto atualizar(@PathVariable String codigo, @RequestBody @Valid Produto produto) {
        return service.atualizar(codigo, produto);
    }

    @DeleteMapping("/{codigo}")
    @Operation(summary = "Inativa um produto")
    public Produto inativar(@PathVariable String codigo) {
        return service.inativar(codigo);
    }
}
