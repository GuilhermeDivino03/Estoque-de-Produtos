package br.com.controleDeEstoque;


import br.com.controleDeEstoque.entity.ProdutoEntity;
import br.com.controleDeEstoque.repository.ProdutoRepository;
import br.com.controleDeEstoque.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private ProdutoEntity produto;

    @BeforeEach
    void setup() {
        produto = new ProdutoEntity();
        produto.setId(1L);
        produto.setNome("Produto Teste");
        produto.setCategoria("Categoria Teste");
        produto.setPreco(10.0);
        produto.setQuantidadeNoEstoque(5);
    }

    @Nested
    @DisplayName("Testes para métodos de listagem")
    class ListagemTestes {
        @Test
        @DisplayName("listarProdutosNoEstoque - fluxo positivo")
        void testListarProdutosNoEstoque() {
            when(produtoRepository.findAll()).thenReturn(Arrays.asList(produto));
            List<ProdutoEntity> produtos = produtoService.listarProdutosNoEstoque();
            assertNotNull(produtos);
            assertFalse(produtos.isEmpty());
            assertEquals(1, produtos.size());
            verify(produtoRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("listarProdutosNoEstoque - lista vazia")
        void testListarProdutosNoEstoqueVazio() {
            when(produtoRepository.findAll()).thenReturn(Collections.emptyList());
            List<ProdutoEntity> produtos = produtoService.listarProdutosNoEstoque();
            assertTrue(produtos.isEmpty());
            verify(produtoRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("listarProdutoPorId - produto encontrado")
        void testListarProdutoPorIdPositivo() {
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            ProdutoEntity result = produtoService.listarProdutoPorId(1L);
            assertNotNull(result);
            assertEquals(produto.getNome(), result.getNome());
            verify(produtoRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("listarProdutoPorId - produto não encontrado")
        void testListarProdutoPorIdNaoEncontrado() {
            when(produtoRepository.findById(1L)).thenReturn(Optional.empty());
            Exception exception = assertThrows(RuntimeException.class, () -> produtoService.listarProdutoPorId(1L));
            assertEquals("Produto não encontrado", exception.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
        }
    }

    @Nested
    @DisplayName("Testes para cadastro de produtos")
    class CadastroTestes {
        @Test
        @DisplayName("cadastrarProduto - fluxo positivo")
        void testCadastrarProduto() {
            when(produtoRepository.save(produto)).thenReturn(produto);
            ProdutoEntity saved = produtoService.cadastrarProduto(produto);
            assertNotNull(saved);
            assertEquals(produto.getNome(), saved.getNome());
            verify(produtoRepository, times(1)).save(produto);
        }

        @Test
        @DisplayName("cadastrarProdutoEmLote - fluxo positivo")
        void testCadastrarProdutoEmLote() {
            List<ProdutoEntity> produtos = Arrays.asList(produto);
            when(produtoRepository.saveAll(produtos)).thenReturn(produtos);
            List<ProdutoEntity> savedList = produtoService.cadastrarProdutoEmLote(produtos);
            assertNotNull(savedList);
            assertFalse(savedList.isEmpty());
            verify(produtoRepository, times(1)).saveAll(produtos);
        }
    }

    @Nested
    @DisplayName("Testes para atualização de informações")
    class AtualizacaoTestes {
        @Test
        @DisplayName("atualizarInformacoesDoProduto - fluxo positivo")
        void testAtualizarInformacoesDoProdutoPositivo() {
            ProdutoEntity novoProduto = new ProdutoEntity();
            novoProduto.setNome("Produto Atualizado");
            novoProduto.setCategoria("Nova Categoria");
            novoProduto.setPreco(20.0);
            novoProduto.setQuantidadeNoEstoque(10);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(produtoRepository.save(any(ProdutoEntity.class))).thenReturn(novoProduto);

            ProdutoEntity atualizado = produtoService.atualizarInformacoesDoProduto(1L, novoProduto);

            assertNotNull(atualizado);
            assertEquals("Produto Atualizado", atualizado.getNome());
            assertEquals("Nova Categoria", atualizado.getCategoria());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }

        @Test
        @DisplayName("atualizarInformacoesDoProduto - produto não encontrado")
        void testAtualizarInformacoesDoProdutoNaoEncontrado() {
            ProdutoEntity novoProduto = new ProdutoEntity();
            when(produtoRepository.findById(1L)).thenReturn(Optional.empty());
            Exception exception = assertThrows(RuntimeException.class, () -> produtoService.atualizarInformacoesDoProduto(1L, novoProduto));
            assertEquals("Tarefa não encontrada", exception.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("atualizarPrecoDoProduto - fluxo positivo")
        void testAtualizarPrecoDoProdutoPositivo() {
            ProdutoEntity novoPreco = new ProdutoEntity();
            novoPreco.setPreco(30.0);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            ProdutoEntity produtoComNovoPreco = new ProdutoEntity();
            produtoComNovoPreco.setPreco(30.0);
            when(produtoRepository.save(any(ProdutoEntity.class))).thenReturn(produtoComNovoPreco);

            ProdutoEntity atualizado = produtoService.atualizarPrecoDoProduto(1L, novoPreco);
            assertNotNull(atualizado);
            assertEquals(30.0, atualizado.getPreco());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }

        @Test
        @DisplayName("atualizarPrecoDoProduto - produto não encontrado")
        void testAtualizarPrecoDoProdutoNaoEncontrado() {
            ProdutoEntity novoPreco = new ProdutoEntity();
            novoPreco.setPreco(30.0);
            when(produtoRepository.findById(1L)).thenReturn(Optional.empty());
            Exception exception = assertThrows(RuntimeException.class, () -> produtoService.atualizarPrecoDoProduto(1L, novoPreco));
            assertEquals("produto não encontrado", exception.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
        }
    }

    @Nested
    @DisplayName("Testes para deleção de produtos")
    class DelecaoTestes {
        @Test
        @DisplayName("deletarProduto - fluxo positivo")
        void testDeletarProduto() {
            doNothing().when(produtoRepository).deleteById(1L);
            produtoService.deletarProduto(1L);
            verify(produtoRepository, times(1)).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("Testes para atualização de estoque")
    class AtualizacaoEstoqueTestes {

        @Test
        @DisplayName("adicionarProdutoAoEstoque - fluxo positivo")
        void testAdicionarProdutoAoEstoquePositivo() {
            int quantidadeAdicionar = 3;
            ProdutoEntity produtoComEstoqueAtualizado = new ProdutoEntity();
            produtoComEstoqueAtualizado.setQuantidadeNoEstoque(produto.getQuantidadeNoEstoque() + quantidadeAdicionar);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(produtoRepository.save(any(ProdutoEntity.class))).thenReturn(produtoComEstoqueAtualizado);

            ProdutoEntity atualizado = produtoService.adicionarProdutoAoEstoque(1L, quantidadeAdicionar);
            assertNotNull(atualizado);
            assertEquals(produto.getQuantidadeNoEstoque() + quantidadeAdicionar, atualizado.getQuantidadeNoEstoque());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }

        @Test
        @DisplayName("adicionarProdutoAoEstoque - quantidade inválida")
        void testAdicionarProdutoAoEstoqueQuantidadeInvalida() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> produtoService.adicionarProdutoAoEstoque(1L, 0));
            assertEquals("A quantidade deve ser maior que 0", ex.getMessage());
            verify(produtoRepository, never()).findById(anyLong());
        }

        @Test
        @DisplayName("adicionarProdutoAoEstoque - produto não encontrado")
        void testAdicionarProdutoAoEstoqueProdutoNaoEncontrado() {
            int quantidadeAdicionar = 3;
            when(produtoRepository.findById(1L)).thenReturn(Optional.empty());
            Exception exception = assertThrows(RuntimeException.class, () -> produtoService.adicionarProdutoAoEstoque(1L, quantidadeAdicionar));
            assertEquals("Produto não encontrado", exception.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("adicionarProdutoAoEstoque - conflito de atualização (OptimisticLockingFailureException)")
        void testAdicionarProdutoAoEstoqueConflitoAtualizacao() {
            int quantidadeAdicionar = 3;
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(produtoRepository.save(any(ProdutoEntity.class)))
                    .thenThrow(new OptimisticLockingFailureException("Conflito"));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> produtoService.adicionarProdutoAoEstoque(1L, quantidadeAdicionar));
            assertEquals("Conflito de atualização. Tente novamente.", ex.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }

        @Test
        @DisplayName("removerProdutoDoEstoque - fluxo positivo")
        void testRemoverProdutoDoEstoquePositivo() {
            int quantidadeRemover = 2;
            ProdutoEntity produtoComEstoqueAtualizado = new ProdutoEntity();
            produtoComEstoqueAtualizado.setQuantidadeNoEstoque(produto.getQuantidadeNoEstoque() - quantidadeRemover);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(produtoRepository.save(any(ProdutoEntity.class))).thenReturn(produtoComEstoqueAtualizado);

            ProdutoEntity atualizado = produtoService.removerProdutoDoEstoque(1L, quantidadeRemover);
            assertNotNull(atualizado);
            assertEquals(produto.getQuantidadeNoEstoque() - quantidadeRemover, atualizado.getQuantidadeNoEstoque());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }

        @Test
        @DisplayName("removerProdutoDoEstoque - quantidade inválida")
        void testRemoverProdutoDoEstoqueQuantidadeInvalida() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> produtoService.removerProdutoDoEstoque(1L, 0));
            assertEquals("A quantidade deve ser maior que 0", ex.getMessage());
            verify(produtoRepository, never()).findById(anyLong());
        }

        @Test
        @DisplayName("removerProdutoDoEstoque - produto não encontrado")
        void testRemoverProdutoDoEstoqueProdutoNaoEncontrado() {
            int quantidadeRemover = 2;
            when(produtoRepository.findById(1L)).thenReturn(Optional.empty());
            Exception exception = assertThrows(IllegalArgumentException.class, () -> produtoService.removerProdutoDoEstoque(1L, quantidadeRemover));
            assertEquals("Produto não encontrado", exception.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("removerProdutoDoEstoque - conflito de atualização (OptimisticLockingFailureException)")
        void testRemoverProdutoDoEstoqueConflitoAtualizacao() {
            int quantidadeRemover = 2;
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(produtoRepository.save(any(ProdutoEntity.class)))
                    .thenThrow(new OptimisticLockingFailureException("Conflito"));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> produtoService.removerProdutoDoEstoque(1L, quantidadeRemover));
            assertEquals("Conflito de atualização. Tente novamente.", ex.getMessage());
            verify(produtoRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).save(any(ProdutoEntity.class));
        }
    }
}
