package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.controller.SupplierOffer;
import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import edu.jmaycon.flowsim.app.product.repositories.repository.ArticleDataRepository;
import edu.jmaycon.flowsim.app.product.event.ArticleDataCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class ArticleDataProductService {

	private final ArticleDataRepository repository;
	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	public ArticleData create(SupplierOffer offer) {
		log.info("Persisting Supplier Offer: {}", offer);

		ArticleData articleData = ArticleData.builder().articleId(offer.catalogId() + "-" + offer.supplierSku())
				.gtin(offer.gtin()).createdAt(LocalDateTime.now()).manufacturerName(offer.manufacturer())
				.description(offer.description()).gtin(offer.gtin()).build();

		ArticleData saved = repository.save(articleData);

		// Centralized event publishing in service layer
		eventPublisher.publishEvent(ArticleDataCreatedEvent.builder().data(saved).build());

		return saved;
	}
}
