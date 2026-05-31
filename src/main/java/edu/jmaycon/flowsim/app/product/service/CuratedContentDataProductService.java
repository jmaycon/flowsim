package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;
import edu.jmaycon.flowsim.app.product.repositories.repository.CuratedContentRepository;
import edu.jmaycon.flowsim.app.product.controller.ProductContent;
import edu.jmaycon.flowsim.app.product.controller.ProductContent.ProductVariant;
import edu.jmaycon.flowsim.app.product.event.CuratedContentCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CuratedContentDataProductService {

	private final CuratedContentRepository repository;
	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	public List<CuratedContentEntity> process(ProductContent input) {
		log.info("Persisting Curated Content: {}", input);

		List<ProductVariant> variants = input.variants();
		List<CuratedContentEntity> saved = new ArrayList<>();

		for (ProductVariant variant : variants) {
			CuratedContentEntity content = CuratedContentEntity.builder()
					.id(CuratedContentEntity.CuratedContentId.builder().templateId(UUID.randomUUID())
							.gtin(variant.gtin()).build())
					.description(input.description()).manufacturer(input.manufacturer())
					.safetyDataSheet(input.safetyDataSheet()).createdAt(LocalDateTime.now()).build();

			CuratedContentEntity savedEntity = repository.save(content);
			saved.add(savedEntity);
		}

		// Publish Domain event with the full list
		eventPublisher.publishEvent(CuratedContentCreatedEvent.builder().data(saved).build());

		return saved;
	}
}
