package edu.jmaycon.flowsim.framework.event;

import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record SystemActionCompletedEvent(String nodeId, String nextNodeId, List<Map<String, String>> resultMap) {
}
