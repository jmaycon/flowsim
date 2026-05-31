package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record CuratedContentCreatedEvent(List<CuratedContentEntity> data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "curated-content";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return data.stream().map(content -> {
			Map<String, String> map = new LinkedHashMap<>();
			map.put("Template Id", content.getId().getTemplateId().toString());
			map.put("GTIN", content.getId().getGtin());
			map.put("Description", content.getDescription());
			map.put("Manufacturer", content.getManufacturer());
			return map;
		}).toList();
	}
}
