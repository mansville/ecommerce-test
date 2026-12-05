package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.model.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ClienteService {
    Integer crea(Cliente cliente);

    Page<Cliente> lista(Pageable pageable);

    Optional<Cliente> cercaPerId(Integer id);

    Optional<Cliente> cercaPerCodiceFiscale(String codiceFiscale);

    Optional<Cliente> cercaPerEmail(String email);
}