package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record ArticleDataClassifiedEvent(ArticleData data, boolean needsSafetDataSheet) implements FlowEvent {
	@Override
	public String nodeId() {
		return "classification";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		Map<String, String> result = new LinkedHashMap<>();
		result.put("Article Id", data.getArticleId());
		result.put("GTIN", data.getGtin() != null ? data.getGtin() : "N/A");
		result.put("Description", data.getDescription());
		result.put("Manufacturer", data.getManufacturerName());
		result.put("Needs SDS", needsSafetDataSheet ? "YES" : "NO");
		return List.of(result);
	}
}
