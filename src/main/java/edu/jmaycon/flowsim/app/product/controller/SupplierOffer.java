package edu.jmaycon.flowsim.app.product.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record SupplierOffer(
		@Schema(description = "Supplier SKU", example = "SUP-12345", requiredMode = Schema.RequiredMode.REQUIRED) String supplierSku,
		@Schema(description = "Catalog ID", example = "CAT-A", requiredMode = Schema.RequiredMode.REQUIRED) String catalogId,
		@Schema(description = "Description", example = "Supplier item description", requiredMode = Schema.RequiredMode.REQUIRED) String description,
		@Schema(description = "GTIN", example = "48976546", nullable = true) String gtin,
		@Schema(description = "Manufacturer", example = "The name of the manufacturer", nullable = true) String manufacturer) {
}
