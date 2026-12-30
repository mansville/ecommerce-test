package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.command.CreaOrdineCommand;
import it.mansville.ecommercetest.model.Cliente;
import it.mansville.ecommercetest.model.DettaglioOrdine;
import it.mansville.ecommercetest.model.Ordine;
import it.mansville.ecommercetest.model.Prodotto;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import it.mansville.ecommercetest.repository.OrdineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdineServiceTest {
    @Mock
    private ClienteServiceImpl clienteService;

    @Mock
    private ProdottoServiceImpl prodottoService;

    @Mock
    private OrdineRepository ordineRepository;

    @InjectMocks
    private OrdineServiceImpl ordineService;

    @Test
    void testCreateAndDelete() {
        var cliente = new Cliente();
        cliente.setNome("Manuel");
        cliente.setCognome("Nucci");
        cliente.setDataNascita(LocalDate.of(1993, 12, 26));
        cliente.setCodiceFiscale("NCCMNL93T26A944D");
        cliente.setEmail("manuel.nucci.52@gmail.com");

        var prodotto = new Prodotto();
        prodotto.setCodice("PROD-001");
        prodotto.setNome("HP Notebook");
        prodotto.setStock(5);

        var dettaglio = new DettaglioOrdine();
        dettaglio.setProdotto(prodotto);
        dettaglio.setQuantita(5);

        var ordine = new Ordine();
        ordine.setId(1);
        ordine.setCliente(cliente);
        ordine.addDettaglio(dettaglio);

        when(clienteService.cercaPerCodiceFiscale("NCCMNL93T26A944D")).thenReturn(Optional.of(cliente));
        when(prodottoService.aggiornaStock("PROD-001", -5)).thenReturn(prodotto);
        when(ordineRepository.save(any(Ordine.class))).thenReturn(ordine);
        var ordineSaved = ordineService.crea(new CreaOrdineCommand("NCCMNL93T26A944D", Map.of("PROD-001", 5)));
        assertThat(ordineSaved).isNotNull();
        verify(clienteService).cercaPerCodiceFiscale("NCCMNL93T26A944D");
        verify(prodottoService).aggiornaStock("PROD-001", -5);
        verify(ordineRepository).save(any(Ordine.class));

        clearInvocations(prodottoService);
        ordine.setStato(StatoOrdine.CONSEGNATO);
        when(ordineRepository.findDetailWithoutCliente(1)).thenReturn(Optional.of(ordine));
        assertThatThrownBy(() -> ordineService.cancella(1)).isInstanceOf(IllegalArgumentException.class);
        verify(ordineRepository).findDetailWithoutCliente(1);
        verify(ordineRepository, never()).delete((Ordine) any());
        verifyNoInteractions(prodottoService);
    }
}