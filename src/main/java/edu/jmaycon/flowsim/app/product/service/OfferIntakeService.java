package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.controller.SupplierOffer;
import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OfferIntakeService {

	private final ArticleDataProductService articleDataProductService;

	public ArticleData process(SupplierOffer request) {
		return articleDataProductService.create(request);
	}
}
