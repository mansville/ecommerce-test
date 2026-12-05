package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.model.Prodotto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProdottoService {
    Integer crea(Prodotto prodotto);

    Page<Prodotto> lista(Pageable pageable);

    Prodotto cercaPerId(Integer id);

    Prodotto cercaPerCodice(String codice);

    Prodotto aggiornaStock(String codice, Integer variazione);
}