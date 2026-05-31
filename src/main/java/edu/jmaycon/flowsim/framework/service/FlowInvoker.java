package edu.jmaycon.flowsim.framework.service;

import edu.jmaycon.flowsim.app.product.FlowTopology;
import edu.jmaycon.flowsim.framework.event.SystemActionCompletedEvent;
import edu.jmaycon.flowsim.framework.event.SystemActionStartedEvent;
import edu.jmaycon.flowsim.framework.model.Edge;
import edu.jmaycon.flowsim.framework.model.ErrorResponse;
import edu.jmaycon.flowsim.framework.model.Node;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.util.function.Supplier;

import static edu.jmaycon.flowsim.framework.engine.ProcessingUtils.convertToResultMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class FlowInvoker {

	private final ApplicationEventPublisher eventPublisher;
	private final FlowTopology flowTopology;
	private final RestClient restClient;

	/**
	 * Standard invocation with automatic processing.
	 */
	public void invokeComponent(String nodeId, Object inputPayload) {
		invokeComponent(nodeId, inputPayload, null);
	}

	/**
	 * Invocation with a custom logic supplier.
	 */
	public void invokeComponent(String nodeId, Object inputPayload, Supplier<Object> work) {
		if (nodeId == null)
			return;

		eventPublisher.publishEvent(SystemActionStartedEvent.builder().nodeId(nodeId).build());

		Node node = findNode(nodeId);
		Object result = null;
		String status = "COMPLETED";

		if (work != null) {
			log.info("Executing custom work for component {}", nodeId);
			try {
				result = work.get();
			} catch (Exception e) {
				log.error("Error in custom work for component {}: {}", nodeId, e.getMessage(), e);
				status = "ERROR";
				result = createError(nodeId, e.getMessage());
			}
		} else if (node != null && node.getApiUrl() != null) {
			log.info("Invoking component {} via REST: {}", nodeId, node.getApiUrl());
			try {
				result = restClient.post().uri("http://localhost:8080" + node.getApiUrl())
						.contentType(MediaType.APPLICATION_JSON).body(inputPayload).retrieve().body(Object.class);
			} catch (HttpClientErrorException | HttpServerErrorException e) {
				log.error("Component {} returned error: {}", nodeId, e.getResponseBodyAsString(), e);
				status = "ERROR";
				try {
					result = e.getResponseBodyAs(ErrorResponse.class);
				} catch (Exception parseEx) {
					result = createError(nodeId, e.getMessage());
				}
			} catch (Exception e) {
				log.error("Unexpected error invoking component {}: {}", nodeId, e.getMessage(), e);
				status = "ERROR";
				result = createError(nodeId, e.getMessage());
			}
		} else {
			// Simulated default processing
			simulateProcessing();
			result = "Default process " + nodeId + " completed";
		}

		String nextNodeId = "ERROR".equals(status) ? null : resolveNextNode(nodeId);
		log.info("Component {} invocation finished with status {}. Next: {}", nodeId, status, nextNodeId);

		eventPublisher.publishEvent(SystemActionCompletedEvent.builder().nodeId(nodeId).nextNodeId(nextNodeId)
				.resultMap(convertToResultMap(result)).build());
	}

	private ErrorResponse createError(String nodeId, String message) {
		return ErrorResponse.builder().message(message).componentId(nodeId).errorCode("INVOCATION_FAILED")
				.timestamp(System.currentTimeMillis()).build();
	}

	private void simulateProcessing() {
		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private Node findNode(String id) {
		return flowTopology.getFlowDefinition().getNodes().stream().filter(n -> n.getId().equals(id)).findFirst()
				.orElse(null);
	}

	private String resolveNextNode(String currentNodeId) {
		return flowTopology.getFlowDefinition().getEdges().stream().filter(e -> e.getSource().equals(currentNodeId))
				.map(Edge::getTarget).findFirst().orElse(null);
	}
}
