package it.mansville.ecommercetest.service;

import it.mansville.ecommercetest.model.Prodotto;
import it.mansville.ecommercetest.repository.ProdottoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdottoServiceTest {
    @Mock
    private ProdottoRepository prodottoRepository;

    @InjectMocks
    private ProdottoServiceImpl prodottoService;

    @Test
    void testCreateFindUpdate() {
        var prodotto = new Prodotto();
        prodotto.setId(1);
        prodotto.setCodice("PROD-001");
        prodotto.setNome("HP Notebook");
        prodotto.setStock(10);

        when(prodottoRepository.existsByCodice("PROD-001")).thenReturn(false);
        when(prodottoRepository.save(any(Prodotto.class))).thenReturn(prodotto);
        var prodottoSaved = prodottoService.crea(prodotto);
        assertThat(prodottoSaved).isNotNull();
        verify(prodottoRepository).existsByCodice("PROD-001");
        verify(prodottoRepository).save(prodotto);

        when(prodottoRepository.findByCodice("PROD-001")).thenReturn(Optional.of(prodotto));
        var prodottoPerCodice = prodottoService.cercaPerCodice("PROD-001");
        assertThat(prodottoPerCodice).isNotNull();
        verify(prodottoRepository).findByCodice("PROD-001");

        when(prodottoRepository.findByCodiceWithLock("PROD-001")).thenReturn(Optional.of(prodotto));
        assertThatThrownBy(() ->
                prodottoService.aggiornaStock("PROD-001", -15))
                .isInstanceOf(IllegalArgumentException.class);
        verify(prodottoRepository).findByCodiceWithLock("PROD-001");
    }
}