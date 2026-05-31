package edu.jmaycon.flowsim.framework.event;

import lombok.Builder;

@Builder
public record SystemActionStartedEvent(String nodeId) {
}
