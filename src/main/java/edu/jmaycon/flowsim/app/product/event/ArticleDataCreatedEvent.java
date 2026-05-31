package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record ArticleDataCreatedEvent(ArticleData data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "article-data";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		Map<String, String> result = new LinkedHashMap<>();
		result.put("Article Id", data.getArticleId());
		result.put("GTIN", data.getGtin() != null ? data.getGtin() : "N/A");
		result.put("Description", data.getDescription());
		result.put("Manufacturer", data.getManufacturerName());
		return List.of(result);
	}
}
