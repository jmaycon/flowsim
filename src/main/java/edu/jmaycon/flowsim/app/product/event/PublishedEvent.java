package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.dto.ValidProduct;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Builder
public record PublishedEvent(List<ValidProduct> data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "publishing";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return data.stream().sorted(Comparator.comparing(e -> e.productEntity().getCreatedAt()))
				.map(PublishedEvent::mapToPublishingResult).toList();
	}

	private static Map<String, String> mapToPublishingResult(ValidProduct validProduct) {
		ProductEntity product = validProduct.productEntity();
		Map<String, String> result = new LinkedHashMap<>();
		result.put("Product Id", product.getProductId().toString());
		result.put("GTIN", product.getGtin() != null ? product.getGtin() : "N/A");
		result.put("Description", product.getDescription());
		result.put("Purchasable Offers", String.join(",", validProduct.purchasableOffers()));
		result.put("Purchasable Variants", product.getDescription());
		result.put("Manufacturer", product.getManufacturer() != null ? product.getManufacturer() : "N/A");
		result.put("Safety Data Sheet",
				product.getSafetyDataSheet() != null && !product.getSafetyDataSheet().isEmpty()
						? product.getSafetyDataSheet()
						: "N/A");
		result.put("Uses Curated Content",
				product.getCuratedContentId() != null ? "YES | " + product.getCuratedContentId() : "NO");
		result.put("Created At", product.getCreatedAt().toString());
		return result;
	}
}
