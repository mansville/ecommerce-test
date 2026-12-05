package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.model.Cliente;
import it.mansville.ecommercetest.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteServiceImpl implements ClienteService {
    private final ClienteRepository clienteRepository;

    @Transactional
    public Integer crea(Cliente cliente) {
        if (clienteRepository.existsByCodiceFiscale(cliente.getCodiceFiscale())) {
            throw new IllegalArgumentException("Inserimento Cliente fallito - Codice Fiscale %s già utilizzato"
                    .formatted(cliente.getCodiceFiscale()));
        }
        if (clienteRepository.existsByEmail(cliente.getEmail())) {
            throw new IllegalArgumentException("Inserimento Cliente fallito - Email %s già utilizzata"
                    .formatted(cliente.getEmail()));
        }

        try {
            return clienteRepository.save(cliente).getId();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Inserimento fallito - Cliente già presente");
        }
    }

    public Page<Cliente> lista(Pageable pageable) {
        return clienteRepository.findAll(pageable);
    }

    public Optional<Cliente> cercaPerId(Integer id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> cercaPerCodiceFiscale(String codiceFiscale) {
        return clienteRepository.findByCodiceFiscale(codiceFiscale);
    }

    public Optional<Cliente> cercaPerEmail(String email) {
        return clienteRepository.findByEmail(email);
    }
}