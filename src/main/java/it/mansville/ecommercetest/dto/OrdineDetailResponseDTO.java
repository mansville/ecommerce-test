package it.mansville.ecommercetest.dto;

import java.util.Set;

public record OrdineDetailResponseDTO(
        Integer id,
        Integer idCliente,
        String nomeCliente,
        String cognomeCliente,
        String emailCliente,
        Set<DettaglioOrdineResponseDTO> dettagli,
        String stato
) {}