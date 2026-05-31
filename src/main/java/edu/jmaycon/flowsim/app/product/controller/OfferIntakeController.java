package edu.jmaycon.flowsim.app.product.controller;

import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import edu.jmaycon.flowsim.app.product.service.OfferIntakeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(OfferIntakeController.ENDPOINT)
@RequiredArgsConstructor
@Tag(name = "Offer Intake", description = "Manual entry for supplier offer data")
public class OfferIntakeController {

	public static final String ENDPOINT = "/api/offer-intake";
	public static final String OPERATION_ID = "offerIntake";

	private final OfferIntakeService service;

	@PostMapping
	@Operation(summary = "Intake offer data", operationId = OPERATION_ID)
	public ArticleData submit(@RequestBody SupplierOffer request) {
		return service.process(request);
	}
}
