package edu.jmaycon.flowsim.framework.event;

import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Map;

public interface FlowEvent {
	String nodeId();

	List<Map<String, String>> resultMap();

	default void start(ApplicationEventPublisher publisher) {
		publisher.publishEvent(new StartEvent(this));
	}

	default void end(ApplicationEventPublisher publisher) {
		publisher.publishEvent(new EndEvent(this));
	}

	default void error(ApplicationEventPublisher publisher, String methodName, Throwable throwable) {
		publisher.publishEvent(new ErrorEvent(this, methodName, throwable.getMessage()));
	}

	record EndEvent(FlowEvent started) {
	}

	record StartEvent(FlowEvent started) {
	}

	record ErrorEvent(FlowEvent started, String methodName, String message) {
	}
}
