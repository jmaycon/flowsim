package flowsim.framework;

import flowsim.framework.model.FlowDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Fallback flow topology provider used when no other FlowTopologyProvider bean
 * is defined in the context.
 */
@Component
@ConditionalOnMissingBean(FlowTopologyProvider.class)
public class FallbackFlowTopologyProvider implements FlowTopologyProvider {

	@Override
	public FlowDefinition getFlowDefinition() {
		return FlowDefinition.builder().nodes(new ArrayList<>()).edges(new ArrayList<>()).build();
	}
}
