package edu.jmaycon.flowsim.app.product;

import edu.jmaycon.flowsim.app.product.controller.*;
import edu.jmaycon.flowsim.framework.model.Edge;
import edu.jmaycon.flowsim.framework.model.FlowDefinition;
import edu.jmaycon.flowsim.framework.model.Node;
import edu.jmaycon.flowsim.framework.model.NodeType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class FlowTopology {

	public FlowDefinition getFlowDefinition() {
		AtomicInteger edgeCounter = new AtomicInteger(0);

		List<Node> nodes = List.of(
				// Manual Inputs
				Node.builder().id("content-curation").type(NodeType.MANUAL).label("Content Curation")
						.operationId(ContentCurationController.OPERATION_ID).x(0).y(0)
						.apiUrl(ContentCurationController.ENDPOINT).build(),

				Node.builder().id("offer-intake").type(NodeType.MANUAL).label("Offer Intake")
						.operationId(OfferIntakeController.OPERATION_ID).x(0).y(400).build(),

				// Data Products
				Node.builder().id("curated-content").type(NodeType.DATA_PRODUCT).stereotype("<<data product>>")
						.label("Curated Content").x(350).y(0).apiUrl(ContentCurationController.ENDPOINT).build(),

				Node.builder().id("article-data").type(NodeType.DATA_PRODUCT).stereotype("<<data product>>")
						.label("Article Data Product").x(350).y(400).apiUrl(OfferIntakeController.ENDPOINT).build(),

				// System Processes
				Node.builder().id("classification").type(NodeType.SYSTEM).label("Classification").x(700).y(200).build(),
				Node.builder().id("grouping").type(NodeType.SYSTEM).label("Grouping").x(1000).y(200).build(),
				Node.builder().id("features").type(NodeType.SYSTEM).label("Features").x(1300).y(200).build(),
				Node.builder().id("assigner").type(NodeType.SYSTEM).label("Product ID Assigner").x(1600).y(200).build(),
				Node.builder().id("publishing").type(NodeType.SYSTEM).label("Publishing").x(1900).y(200).build(),
				Node.builder().id("invalid-product").type(NodeType.EVENT).stereotype("<<event>>")
						.label("Product With Low Quality").x(1900).y(-200).build(),

				// Final Data Product
				Node.builder().id("product-data").type(NodeType.DATA_PRODUCT).stereotype("<<data product>>")
						.label("Product Content Data Product").x(2200).y(200).build());

		List<Edge> edges = List.of(
				// Start paths
				edge(edgeCounter, "content-curation", "curated-content"),
				edge(edgeCounter, "offer-intake", "article-data"),

				// Convergence to Classification
				edge(edgeCounter, "curated-content", "classification"),
				edge(edgeCounter, "article-data", "classification"),

				// Linear Pipeline
				edge(edgeCounter, "classification", "grouping"), edge(edgeCounter, "grouping", "features"),
				edge(edgeCounter, "features", "assigner"), edge(edgeCounter, "assigner", "publishing"),
				edge(edgeCounter, "assigner", "invalid-product"),
				edge(edgeCounter, "invalid-product", "content-curation"),
				edge(edgeCounter, "publishing", "product-data"));

		return FlowDefinition.builder().nodes(nodes).edges(edges).build();
	}

	private Edge edge(AtomicInteger counter, String source, String target) {
		return Edge.builder().id("e-" + counter.incrementAndGet()).source(source).target(target).build();
	}
}
