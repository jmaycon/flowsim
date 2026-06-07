package agents.orchestrator;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(OrchestratorController.ENDPOINT)
@RequiredArgsConstructor
@Tag(name = "Orchestrator", description = "Entry point for agentic case orchestration")
public class OrchestratorController {

	public static final String ENDPOINT = "/api/orchestrator";
	public static final String OPERATION_ID = "orchestrationIntake";

	private final OrchestrationService service;
	private final ToolRegistryStore toolRegistryStore;

	public record ToolDto(String name, String description, boolean enabled) {
	}

	@PostMapping
	@Operation(summary = "Orchestrate case investigation", operationId = OPERATION_ID)
	public String investigate(@RequestBody InvestigationRequest request) {
		service.process(request);
		return "Started investigation: " + request.question();
	}

	@GetMapping("/tools")
	@Operation(summary = "List all available tools and their enabled status")
	public List<ToolDto> listTools() {
		return toolRegistryStore.getAllAvailableTools().stream().map(t -> {
			String name = t.getToolDefinition().name();
			String desc = t.getToolDefinition().description();
			boolean enabled = toolRegistryStore.isEnabled(name);
			return new ToolDto(name, desc != null ? desc : "", enabled);
		}).toList();
	}

	@PostMapping("/tools/{name}/enable")
	@Operation(summary = "Enable a tool by name")
	public void enableTool(@PathVariable String name) {
		toolRegistryStore.enableTool(name);
	}

	@PostMapping("/tools/{name}/disable")
	@Operation(summary = "Disable a tool by name")
	public void disableTool(@PathVariable String name) {
		toolRegistryStore.disableTool(name);
	}

	@GetMapping("/prompt")
	@Operation(summary = "Get current system prompt template")
	public String getPrompt() {
		return service.getPromptDefinition();
	}
}
