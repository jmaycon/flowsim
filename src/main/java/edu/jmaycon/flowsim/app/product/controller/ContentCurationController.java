package edu.jmaycon.flowsim.app.product.controller;

import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;
import edu.jmaycon.flowsim.app.product.service.CuratedContentDataProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ContentCurationController.ENDPOINT)
@RequiredArgsConstructor
@Tag(name = "Content Curation", description = "Manual entry for product content curation")
public class ContentCurationController {

	public static final String ENDPOINT = "/api/content-curation";
	public static final String OPERATION_ID = "inputCuratedContent";

	private final CuratedContentDataProductService service;

	@PostMapping
	@Operation(summary = "Curate product content", operationId = OPERATION_ID)
	public List<CuratedContentEntity> curate(@RequestBody ProductContent input) {
		return service.process(input);
	}
}
