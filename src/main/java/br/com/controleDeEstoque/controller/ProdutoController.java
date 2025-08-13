package br.com.controleDeEstoque.controller;

import br.com.controleDeEstoque.entity.ProdutoEntity;
import br.com.controleDeEstoque.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public List<ProdutoEntity> listarProdutos() {
       return produtoService.listarProdutosNoEstoque();
    }

    @GetMapping("/{id}")
    public ProdutoEntity listarProdutoPorId(@PathVariable Long id){
        return produtoService.listarProdutoPorId(id);
    }

    @PostMapping("/cadastrar/produto")
    public ProdutoEntity criarProduto(@RequestBody ProdutoEntity produto){
        return produtoService.cadastrarProduto(produto);
    }

    @PostMapping("/lote")
    public List<ProdutoEntity> criarMassaDeProdutosEmLote(@RequestBody List<ProdutoEntity> produto){
        return produtoService.cadastrarProdutoEmLote(produto);
    }


    @PostMapping("/{id}/estoque/adicionar")
    public ResponseEntity<ProdutoEntity> adicionarQuantidadeDeProdutosAoEstoque(@PathVariable Long id,@RequestParam int quantidade){
        var produto = produtoService.adicionarProdutoAoEstoque(id, quantidade);
        return ResponseEntity.ok(produto);
    }

    @PostMapping("/{id}/estoque/remover")
    public ResponseEntity<ProdutoEntity> removerQuantidadeDeProdutosAoEstoque(@PathVariable Long id, @RequestParam int quantidade){
        var produto = produtoService.removerProdutoDoEstoque(id, quantidade);
        return ResponseEntity.ok(produto);
    }

    @PutMapping("/{id}/atualizacao/dados/do/produto")
    public ProdutoEntity atualizarProduto(@PathVariable long id, @RequestBody ProdutoEntity novoPreco) {
        return produtoService.atualizarInformacoesDoProduto(id, novoPreco);
    }

    @PutMapping("/{id}/novo/preco")
    public ProdutoEntity atualizarPrecoDoProduto(@PathVariable Long id, @RequestBody ProdutoEntity novoPreco){
        return produtoService.atualizarPrecoDoProduto(id, novoPreco);
    }

    @DeleteMapping("/deletar/estoque/{id}")
    public void deletarProduto(@PathVariable Long id){
        produtoService.deletarProduto(id);
    }

}
