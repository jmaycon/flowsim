package edu.jmaycon.flowsim.framework.event;

import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record ManualActionResultEvent(String nodeId, String nextNodeId, Object payload,
		List<Map<String, String>> resultMap) {
}
