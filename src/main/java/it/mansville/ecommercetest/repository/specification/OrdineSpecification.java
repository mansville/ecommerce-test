package it.mansville.ecommercetest.repository.specification;

import it.mansville.ecommercetest.model.Ordine;
import it.mansville.ecommercetest.model.type.StatoOrdine;
import org.springframework.data.jpa.domain.Specification;

public final class OrdineSpecification {
    private OrdineSpecification() {}

    public static Specification<Ordine> withCodiceFiscale(String codiceFiscale) {
        return (root, query, criteriaBuilder) ->
                codiceFiscale != null && !codiceFiscale.isBlank() ?
                        criteriaBuilder.equal(root.get("cliente").get("codiceFiscale"), codiceFiscale) : null;
    }

    public static Specification<Ordine> withStato(StatoOrdine stato) {
        return (root, query, criteriaBuilder) ->
                stato != null ?
                        criteriaBuilder.equal(root.get("stato"), stato) : null;
    }
}