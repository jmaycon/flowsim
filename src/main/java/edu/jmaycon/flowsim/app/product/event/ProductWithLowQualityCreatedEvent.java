package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record ProductWithLowQualityCreatedEvent(List<ProductEntity> data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "invalid-product";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return data.stream().map(product -> {
			Map<String, String> map = new LinkedHashMap<>();
			map.put("Product Id", product.getProductId().toString());
			map.put("GTIN", product.getGtin() != null ? product.getGtin() : "N/A");
			map.put("Description", product.getDescription());
			map.put("Error", product.getValidationError());
			return map;
		}).toList();
	}
}
