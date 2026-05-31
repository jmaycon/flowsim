package edu.jmaycon.flowsim.app.product.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import java.util.List;

@Builder
public record ProductContent(
		@Schema(description = "Product description", example = "High-quality cotton t-shirt", requiredMode = Schema.RequiredMode.REQUIRED) String description,
		@Schema(description = "Manufacturer Name", example = "Manufacturer name", requiredMode = Schema.RequiredMode.REQUIRED) String manufacturer,
		@Schema(description = "Safety data sheet description", example = "Non-hazardous material", nullable = true) String safetyDataSheet,
		@Schema(description = "List of product variants", nullable = true) List<ProductVariant> variants) {
	@Builder
	public record ProductVariant(
			@Schema(description = "Variant name", example = "Red XL", requiredMode = Schema.RequiredMode.REQUIRED) String name,
			@Schema(description = "GTIN", example = "4000123456789", requiredMode = Schema.RequiredMode.REQUIRED) String gtin) {
	}
}
