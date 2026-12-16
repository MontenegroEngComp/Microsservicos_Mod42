package br.com.rpires.produto.service;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.rpires.produto.domain.Produto;
import br.com.rpires.produto.exception.NaoEncontradoException;
import br.com.rpires.produto.repository.IProdutoRepository;

@Service
public class ProdutoService {

    private final IProdutoRepository repository;

    public ProdutoService(IProdutoRepository repository) {
        this.repository = repository;
    }

    public Page<Produto> buscar(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Produto> buscarPorStatus(Produto.Status status, Pageable pageable) {
        return repository.findAllByStatus(status, pageable);
    }

    public Produto buscarPorCodigo(String codigo) {
        return repository.findByCodigo(padronizar(codigo))
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado: código " + codigo));
    }

    public Produto cadastrar(Produto produto) {
        produto.setCodigo(padronizar(produto.getCodigo()));
        produto.setStatus(Produto.Status.ATIVO);
        return repository.insert(produto);
    }

    public Produto atualizar(String codigo, Produto novo) {
        Produto atual = buscarPorCodigo(codigo);
        novo.setId(atual.getId());
        novo.setCodigo(padronizar(novo.getCodigo()));
        novo.setStatus(atual.getStatus());
        return repository.save(novo);
    }

    // O produto pode estar em vendas antigas: por isso, não é apagado.
    public Produto inativar(String codigo) {
        Produto produto = buscarPorCodigo(codigo);
        produto.setStatus(Produto.Status.INATIVO);
        return repository.save(produto);
    }

    // a1 e A1 são o mesmo produto.
    private String padronizar(String codigo) {
        return codigo.toUpperCase(Locale.ROOT);
    }
}
