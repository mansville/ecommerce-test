package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.command.CreaOrdineCommand;
import it.mansville.ecommercetest.model.Ordine;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrdineService {
    Integer crea(CreaOrdineCommand command);

    Page<Ordine> listaConFiltro(String codiceFiscale, StatoOrdine stato, Pageable pageable);

    Optional<Ordine> cercaPerId(Integer id);

    void consegna(Integer ordineId);

    void cancella(Integer ordineId);
}