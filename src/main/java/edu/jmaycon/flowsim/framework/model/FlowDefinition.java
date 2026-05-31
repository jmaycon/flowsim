package edu.jmaycon.flowsim.framework.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowDefinition {
	private List<Node> nodes;
	private List<Edge> edges;
}
