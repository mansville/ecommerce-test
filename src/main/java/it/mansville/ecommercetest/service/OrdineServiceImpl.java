package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.command.CreaOrdineCommand;
import it.mansville.ecommercetest.model.DettaglioOrdine;
import it.mansville.ecommercetest.model.Ordine;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import it.mansville.ecommercetest.repository.OrdineRepository;
import it.mansville.ecommercetest.repository.specification.OrdineSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrdineServiceImpl implements OrdineService {
    private final OrdineRepository ordineRepository;

    private final ClienteService clienteService;

    private final ProdottoService prodottoService;

    @Transactional
    public Integer crea(CreaOrdineCommand command) {
        var ordine = new Ordine();

        var cliente = clienteService.cercaPerCodiceFiscale(command.codiceFiscale())
                .orElseThrow(() -> new IllegalArgumentException("Creazione Ordine fallito - Cliente con CF %s non trovato"
                        .formatted(command.codiceFiscale())));

        ordine.setCliente(cliente);

        for (var cq : command.dettagli().entrySet()) {
            var dettaglio = new DettaglioOrdine();
            var prodotto = prodottoService.aggiornaStock(cq.getKey(), -cq.getValue());

            dettaglio.setProdotto(prodotto);
            dettaglio.setQuantita(cq.getValue());
            ordine.addDettaglio(dettaglio);
        }

        return ordineRepository.save(ordine).getId();
    }

    public Page<Ordine> listaConFiltro(String codiceFiscale, StatoOrdine stato, Pageable pageable) {
        var specification = Specification
                .where(OrdineSpecification.withCodiceFiscale(codiceFiscale))
                .and(OrdineSpecification.withStato(stato));

        return ordineRepository.findAll(specification, pageable);
    }

    public Optional<Ordine> cercaPerId(Integer id) {
        return ordineRepository.findDetailFull(id);
    }

    @Transactional
    public void consegna(Integer ordineId) {
        var ordine = ordineRepository.findById(ordineId)
                .orElseThrow(() -> new IllegalArgumentException("Consegna fallita - Ordine %d non trovato"
                        .formatted(ordineId)));

        ordine.setStato(StatoOrdine.CONSEGNATO);
    }

    @Transactional
    public void cancella(Integer ordineId) {
        var ordine = ordineRepository.findDetailWithoutCliente(ordineId)
                .orElseThrow(() -> new IllegalArgumentException("Cancellazione fallita - Ordine %d non trovato"
                        .formatted(ordineId)));

        if (StatoOrdine.CONSEGNATO.equals(ordine.getStato())) {
            throw new IllegalArgumentException("Cancellazione fallita - Ordine %d già consegnato"
                    .formatted(ordineId));
        }

        ordine.getDettagli().stream()
                .sorted(Comparator.comparingInt(d -> d.getProdotto().getId()))
                .forEach(d -> prodottoService.aggiornaStock(d.getProdotto().getCodice(), d.getQuantita()));

        ordineRepository.delete(ordine);
    }
}