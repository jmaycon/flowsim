package flowsim.framework;

import flowsim.framework.model.FlowDefinition;

/**
 * Interface to provide the system flow topology definition. Implemented by the
 * Orchestrator to define the actual workflow.
 */
public interface FlowTopologyProvider {
	FlowDefinition getFlowDefinition();
}
