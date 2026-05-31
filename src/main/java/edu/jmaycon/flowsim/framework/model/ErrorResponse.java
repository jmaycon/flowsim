package edu.jmaycon.flowsim.framework.model;

import lombok.Builder;

@Builder
public record ErrorResponse(String message, String componentId, String errorCode, long timestamp) {
}
