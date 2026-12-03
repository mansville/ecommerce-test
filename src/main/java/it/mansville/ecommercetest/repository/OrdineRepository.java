package it.mansville.ecommercetest.repository;

import it.mansville.ecommercetest.model.Ordine;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdineRepository extends JpaRepository<Ordine, Integer>, JpaSpecificationExecutor<Ordine> {
    int countByStato(StatoOrdine stato);
}