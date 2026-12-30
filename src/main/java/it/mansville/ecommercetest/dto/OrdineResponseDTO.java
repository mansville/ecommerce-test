package it.mansville.ecommercetest.dto;

public record OrdineResponseDTO(
        Integer id,
        Integer idCliente,
        String nomeCliente,
        String cognomeCliente,
        String emailCliente,
        String stato
) {}