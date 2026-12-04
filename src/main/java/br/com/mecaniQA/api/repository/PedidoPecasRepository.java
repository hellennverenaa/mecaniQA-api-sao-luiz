package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoPecasRepository extends JpaRepository<PedidoPecas, Long> {

    @Query("SELECT DISTINCT p FROM PedidoPecas p LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.peca WHERE p.codigo = :codigo")
    Optional<PedidoPecas> findByIdWithItens(@Param("codigo") Long codigo);

    @Query("SELECT DISTINCT p FROM PedidoPecas p LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.peca ORDER BY p.codigo ASC")
    List<PedidoPecas> findAllWithItensOrderByCodigoAsc();
}
