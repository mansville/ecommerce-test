package it.mansville.ecommercetest.repository;

import it.mansville.ecommercetest.model.Ordine;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrdineRepository extends JpaRepository<Ordine, Integer>, JpaSpecificationExecutor<Ordine> {
    @NonNull
    @Override
    @EntityGraph(attributePaths = { "cliente" })
    Page<Ordine> findAll(@Nullable Specification<Ordine> specification, @Nullable Pageable pageable);

    @Query("SELECT o FROM Ordine o WHERE o.id = :id")
    @EntityGraph(attributePaths = { "cliente", "dettagli", "dettagli.prodotto" })
    Optional<Ordine> findDetailFull(@Param("id") Integer id);

    @Query("SELECT o FROM Ordine o WHERE o.id = :id")
    @EntityGraph(attributePaths = { "dettagli", "dettagli.prodotto" })
    Optional<Ordine> findDetailWithoutCliente(@Param("id") Integer id);
}