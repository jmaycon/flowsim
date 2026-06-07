package agents.orchestrator;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record InvestigationRequest(
		@Schema(description = "The question or lead to investigate", example = "Who stole the museum artifact?", requiredMode = Schema.RequiredMode.REQUIRED) String question,

		@Schema(description = "The conversation/case session ID", example = "case-007", requiredMode = Schema.RequiredMode.REQUIRED) String conversationId) {
}
