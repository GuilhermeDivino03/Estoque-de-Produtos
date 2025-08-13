package br.com.controleDeEstoque.service;

import br.com.controleDeEstoque.entity.ProdutoEntity;
import br.com.controleDeEstoque.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    public List<ProdutoEntity> listarProdutosNoEstoque(){
        return produtoRepository.findAll();
    }

    public ProdutoEntity listarProdutoPorId(@PathVariable Long id){
        return produtoRepository.findById(id).orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public ProdutoEntity cadastrarProduto( @RequestBody ProdutoEntity produto){
        return produtoRepository.save(produto);
    }

    public List<ProdutoEntity> cadastrarProdutoEmLote(@RequestBody List<ProdutoEntity> produto){
        return produtoRepository.saveAll(produto);
    }

    public ProdutoEntity atualizarInformacoesDoProduto(Long id, ProdutoEntity novoProduto){
        ProdutoEntity produtoEntity = produtoRepository.findById(id).orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        produtoEntity.setNome(novoProduto.getNome());
        produtoEntity.setCategoria(novoProduto.getCategoria());
        produtoEntity.setPreco(novoProduto.getPreco());
        produtoEntity.setQuantidadeNoEstoque(novoProduto.getQuantidadeNoEstoque());
        return produtoRepository.save(produtoEntity);
    }

    public void deletarProduto(Long id){
        produtoRepository.deleteById(id);
    }

    public ProdutoEntity atualizarPrecoDoProduto(Long id, ProdutoEntity novoPreco){
        ProdutoEntity produtoEntity = produtoRepository.findById(id).orElseThrow(() -> new RuntimeException("produto não encontrado"));
        produtoEntity.setPreco(novoPreco.getPreco());
        return produtoRepository.save(produtoEntity);
    }
    @Transactional
    public ProdutoEntity adicionarProdutoAoEstoque(Long id, int quantidadeNoEstoque){
        if (quantidadeNoEstoque <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que 0");
        try {
            ProdutoEntity produtoEntity = produtoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
            produtoEntity.aumentarEstoque(quantidadeNoEstoque);
            ProdutoEntity adicionarNovaQuantidadeAoEstoque = produtoRepository.save(produtoEntity);
            return adicionarNovaQuantidadeAoEstoque;
        }catch (OptimisticLockingFailureException exception){
            throw new IllegalStateException("Conflito de atualização. Tente novamente.");
        }
    }

    @Transactional
    public ProdutoEntity removerProdutoDoEstoque(Long id, int quantidadeNoEstoque) {
        if (quantidadeNoEstoque <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que 0");
        try {
            ProdutoEntity produtoEntity = produtoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
            produtoEntity.diminuirEstoque(quantidadeNoEstoque);
            ProdutoEntity removerNovaQuantidadeDoEstoque = produtoRepository.save(produtoEntity);
            return removerNovaQuantidadeDoEstoque;
        } catch (OptimisticLockingFailureException exception) {
            throw new IllegalStateException("Conflito de atualização. Tente novamente.");
        }
    }
}
