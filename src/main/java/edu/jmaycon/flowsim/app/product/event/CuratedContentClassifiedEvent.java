package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.dto.ClassifiedCuratedContent;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record CuratedContentClassifiedEvent(List<ClassifiedCuratedContent> data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "classification";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return data.stream().map(classified -> {
			Map<String, String> map = new LinkedHashMap<>();
			map.put("GTIN", classified.content().getId().getGtin());
			map.put("Description", classified.content().getDescription());
			map.put("Manufacturer", classified.content().getManufacturer());
			map.put("Needs SDS", classified.needsSafetyDataSheet() ? "YES" : "NO");
			return map;
		}).toList();
	}
}
