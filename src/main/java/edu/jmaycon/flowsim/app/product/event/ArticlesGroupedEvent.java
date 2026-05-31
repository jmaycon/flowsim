package edu.jmaycon.flowsim.app.product.event;

import edu.jmaycon.flowsim.app.product.dto.ContentGroup;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Builder
public record ArticlesGroupedEvent(List<ContentGroup> data) implements FlowEvent {
	@Override
	public String nodeId() {
		return "grouping";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return data.stream().map(group -> {
			Map<String, String> map = new LinkedHashMap<>();
			map.put("Group Id", group.contentIdentity().groupId().toString());
			map.put("GTIN", group.contentIdentity().gtin() != null ? group.contentIdentity().gtin() : "N/A");
			map.put("Description", group.contentIdentity().description());
			map.put("Manufacturer", group.contentIdentity().manufacturer());
			map.put("Articles Count", String.valueOf(group.articleIds().size()));
			map.put("Needs SDS", group.contentIdentity().needsSafetyDataSheet() ? "YES" : "NO");
			return map;
		}).toList();
	}
}
