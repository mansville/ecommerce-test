package it.mansville.ecommercetest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.mansville.ecommercetest.dto.ClienteRequestDTO;
import it.mansville.ecommercetest.dto.ClienteResponseDTO;
import it.mansville.ecommercetest.mapper.ClienteMapper;
import it.mansville.ecommercetest.service.ClienteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
@RequestMapping("/api/clienti")
@Tag(name = "Clienti", description = "API REST per l'aggiunta e la ricerca dei clienti")
public class ClienteController {
    private final ClienteMapper clienteMapper;

    private final ClienteService clienteService;

    @PostMapping
    @Operation(summary = "Aggiunge un nuovo cliente, restituendo il suo id in caso di successo")
    public ResponseEntity<Integer> crea(@RequestBody @Valid ClienteRequestDTO clienteDTO) {
        var id = clienteService.crea(clienteMapper.toEntity(clienteDTO));

        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri())
                .body(id);
    }

    @GetMapping
    @Operation(summary = "Cerca tutti i clienti, restituendo una lista paginata")
    public ResponseEntity<Page<ClienteResponseDTO>> lista(Pageable pageable) {
        return ResponseEntity.ok(clienteService.lista(pageable).map(clienteMapper::toDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Cerca un cliente con uno specifico id")
    public ResponseEntity<ClienteResponseDTO> cercaPerId(@PathVariable @NotNull @Positive Integer id) {
        return clienteService.cercaPerId(id)
                .map(clienteMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/codice-fiscale/{codiceFiscale}")
    @Operation(summary = "Cerca un cliente con uno specifico codice fiscale")
    public ResponseEntity<ClienteResponseDTO> cercaPerCodiceFiscale(
            @PathVariable @NotBlank @Pattern(regexp = "^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$")
            String codiceFiscale) {
        return clienteService.cercaPerCodiceFiscale(codiceFiscale)
                .map(clienteMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Cerca un cliente con uno specifico indirizzo email")
    public ResponseEntity<ClienteResponseDTO> cercaPerEmail(@PathVariable @NotBlank @Email String email) {
        return clienteService.cercaPerEmail(email)
                .map(clienteMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}