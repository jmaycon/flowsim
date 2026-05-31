package edu.jmaycon.flowsim.framework.controller;

import edu.jmaycon.flowsim.app.product.FlowTopology;
import edu.jmaycon.flowsim.framework.model.FlowDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/flow")
@RequiredArgsConstructor
@Tag(name = "Flow", description = "Endpoints for managing the system flow topology")
public class FlowController {

	private final FlowTopology flowTopology;

	@GetMapping
	@Operation(summary = "Get current flow definition", operationId = "getFlow")
	public FlowDefinition getFlow() {
		return flowTopology.getFlowDefinition();
	}
}
