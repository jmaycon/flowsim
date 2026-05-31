package edu.jmaycon.flowsim.app.product.dto;

import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;

import java.util.List;

public record ValidProduct(ProductEntity productEntity, List<String> purchasableOffers) {
}
