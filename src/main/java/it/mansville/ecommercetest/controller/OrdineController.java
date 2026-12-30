package it.mansville.ecommercetest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.mansville.ecommercetest.dto.OrdineDetailResponseDTO;
import it.mansville.ecommercetest.dto.OrdineRequestDTO;
import it.mansville.ecommercetest.dto.OrdineResponseDTO;
import it.mansville.ecommercetest.mapper.OrdineMapper;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import it.mansville.ecommercetest.service.OrdineService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@RequestMapping("/api/ordini")
@Tag(name = "Ordini", description = "API REST per la creazione, la ricerca, la consegna e la cancellazione degli ordini")
public class OrdineController {
    private final OrdineMapper ordineMapper;

    private final OrdineService ordineService;

    @PostMapping
    @Operation(summary = "Crea un nuovo ordine, restituendo il suo id in caso di successo e aggiornando lo stock dei prodotti richiesti")
    public ResponseEntity<Integer> crea(@RequestBody @Valid OrdineRequestDTO ordineDTO) {
        var id = ordineService.crea(ordineMapper.toCommand(ordineDTO));

        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri())
                .body(id);
    }

    @GetMapping
    @Operation(summary = "Cerca tutti gli ordini, filtrandoli all'occorrenza per codice fiscale del cliente e per stato dell'ordine, restituendo una lista paginata")
    public ResponseEntity<Page<OrdineResponseDTO>> lista(
            @RequestParam(required = false) @Pattern(regexp = "^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$")
            String codiceFiscale,
            @RequestParam(required = false)
            StatoOrdine stato,
            Pageable pageable) {
        return ResponseEntity.ok(ordineService.listaConFiltro(codiceFiscale, stato, pageable).map(ordineMapper::toDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Cerca un ordine con uno specifico id")
    public ResponseEntity<OrdineDetailResponseDTO> cercaPerId(@PathVariable @NotNull @Positive Integer id) {
        return ordineService.cercaPerId(id)
                .map(ordineMapper::toDetailDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/consegna")
    @Operation(summary = "Cambia lo stato di uno specifico ordine, impostandolo come consegnato")
    public ResponseEntity<Void> consegna(@PathVariable @Positive Integer id) {
        ordineService.consegna(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Tenta la cancellazione di un ordine ancora non consegnato, reimpostando gli stock dei relativi prodotti")
    public ResponseEntity<Void> cancella(@PathVariable @Positive Integer id) {
        ordineService.cancella(id);

        return ResponseEntity.noContent().build();
    }
}