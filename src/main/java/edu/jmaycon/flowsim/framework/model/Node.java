package edu.jmaycon.flowsim.framework.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Node {
	private String id;
	private NodeType type;
	private String stereotype;
	private String operationId;
	private String label;
	private int x;
	private int y;
	private String apiUrl;
}
