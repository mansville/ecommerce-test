package it.mansville.ecommercetest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.mansville.ecommercetest.command.AggiornaStockCommand;
import it.mansville.ecommercetest.dto.ProdottoRequestDTO;
import it.mansville.ecommercetest.dto.ProdottoResponseDTO;
import it.mansville.ecommercetest.mapper.ProdottoMapper;
import it.mansville.ecommercetest.service.ProdottoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prodotti")
@Tag(name = "Prodotti", description = "API REST per l'aggiunta, la ricerca e la gestione dello stock dei prodotti")
public class ProdottoController {
    private final ProdottoMapper prodottoMapper;

    private final ProdottoService prodottoService;

    @PostMapping
    @Operation(summary = "Aggiunge un nuovo prodotto, restituendo il suo id in caso di successo")
    public ResponseEntity<Integer> crea(@RequestBody @Valid ProdottoRequestDTO prodottoDTO) {
        var id = prodottoService.crea(prodottoMapper.toEntity(prodottoDTO));

        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri())
                .body(id);
    }

    @GetMapping
    @Operation(summary = "Cerca tutti i prodotti, restituendo una lista paginata")
    public ResponseEntity<Page<ProdottoResponseDTO>> lista(Pageable pageable) {
        return ResponseEntity.ok(prodottoService.lista(pageable).map(prodottoMapper::toDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Cerca un prodotto con uno specifico id")
    public ResponseEntity<ProdottoResponseDTO> cercaPerId(@PathVariable @NotNull @Positive Integer id) {
        var prodotto = prodottoService.cercaPerId(id);

        if (prodotto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(prodottoMapper.toDTO(prodotto));
    }

    @GetMapping("/codice/{codice}")
    @Operation(summary = "Cerca un prodotto con uno specifico codice")
    public ResponseEntity<ProdottoResponseDTO> cercaPerCodice(@PathVariable @NotBlank String codice) {
        var prodotto = prodottoService.cercaPerCodice(codice);

        if (prodotto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(prodottoMapper.toDTO(prodotto));
    }

    @PatchMapping("/codice/{codice}")
    @Operation(summary = "Tenta l'aggiornamento dello stock di un prodotto con uno specifico codice, restituendo un riepilogo della situazione aggiornata")
    public ResponseEntity<ProdottoResponseDTO> aggiornaStock(
            @PathVariable @NotBlank String codice,
            @RequestBody @Valid AggiornaStockCommand command) {
        return ResponseEntity.ok(prodottoMapper.toDTO(prodottoService.aggiornaStock(codice, command.variazione())));
    }
}