package edu.jmaycon.flowsim.app.product.dto;

import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;

import java.util.List;

public record InvalidProduct(ProductEntity productEntity, List<String> purchasableOffers) {
}
