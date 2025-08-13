package br.com.controleDeEstoque.repository;

import br.com.controleDeEstoque.entity.ProdutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {
}
