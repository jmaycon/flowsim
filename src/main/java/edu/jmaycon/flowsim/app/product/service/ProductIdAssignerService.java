package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.dto.ContentGroup;
import edu.jmaycon.flowsim.app.product.event.FeatureSelectedEvent;
import edu.jmaycon.flowsim.app.product.event.ProductWithLowQualityCreatedEvent;
import edu.jmaycon.flowsim.app.product.event.ValidProductCreatedEvent;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductGroupMapEntity;
import edu.jmaycon.flowsim.app.product.repositories.repository.ProductGroupMapRepository;
import edu.jmaycon.flowsim.app.product.repositories.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductIdAssignerService {

	private final ApplicationEventPublisher eventPublisher;
	private final ProductRepository productRepository;
	private final ProductGroupMapRepository productGroupMapRepository;

	public String assign(Object input) {
		log.info("Assigning ID to: {}", input);
		return "Assigned unique ID to: " + (input != null ? input.toString() : "null");
	}

	@EventListener
	@Async
	@Transactional
	public void onFeatureSelected(FeatureSelectedEvent event) {
		log.info("Received FeatureSelectedEvent. Triggering ID assignment.");
		event.data().forEach(this::saveProducts);

		List<ProductEntity> products = productRepository.findAll();
		Map<Boolean, List<ProductEntity>> mapProducts = products.stream()
				.collect(Collectors.partitioningBy(p -> p.getValidationError() == null));
		List<ProductEntity> validProducts = mapProducts.get(Boolean.TRUE);
		List<ProductEntity> invalidProducts = mapProducts.get(Boolean.FALSE);
		if (!validProducts.isEmpty()) {
			eventPublisher.publishEvent(ValidProductCreatedEvent.builder().data(validProducts).build());
		}
		if (!invalidProducts.isEmpty()) {
			eventPublisher.publishEvent(ProductWithLowQualityCreatedEvent.builder().data(invalidProducts).build());
		}
	}

	public void saveProducts(ContentGroup contentGroup) {
		if (contentGroup == null)
			return;

		ProductGroupMapEntity gpMap = productGroupMapRepository.findById(contentGroup.contentIdentity().groupId())
				.orElse(null);
		String validationError = validate(contentGroup);

		if (gpMap == null) {
			ProductEntity product = ProductEntity.builder().productId(UUID.randomUUID())
					.description(contentGroup.contentIdentity().description())
					.gtin(contentGroup.contentIdentity().gtin())
					.manufacturer(contentGroup.contentIdentity().manufacturer()).validationError(validationError)
					.curatedContentId(contentGroup.contentIdentity().curatedContentId()).createdAt(LocalDateTime.now())
					.build();

			ProductEntity savedProduct = productRepository.save(product);

			ProductGroupMapEntity newMap = ProductGroupMapEntity.builder()
					.groupId(contentGroup.contentIdentity().groupId()).productId(savedProduct.getProductId()).build();
			productGroupMapRepository.save(newMap);
		} else {
			ProductEntity product = productRepository.findById(gpMap.getProductId()).orElseThrow();
			product.setDescription(contentGroup.contentIdentity().description());
			product.setGtin(contentGroup.contentIdentity().gtin());
			product.setManufacturer(contentGroup.contentIdentity().manufacturer());
			product.setValidationError(validationError);
			product.setCuratedContentId(contentGroup.contentIdentity().curatedContentId());
			productRepository.save(product);
		}
	}

	@EventListener
	@Async
	public void onInvalidProductCreated(ProductWithLowQualityCreatedEvent event) {
		log.info("Received ProductWithLowQualityCreatedEvent. Terminal state for invalid products reached.");
	}

	private static String validate(ContentGroup contentGroup) {
		return needsSafetyDataSheet(contentGroup) ? null : "Product needs Safety Data Sheet";
	}

	private static boolean needsSafetyDataSheet(ContentGroup contentGroup) {
		Boolean needsSafetyDataSheet = contentGroup.contentIdentity().needsSafetyDataSheet();
		return !needsSafetyDataSheet || (contentGroup.contentIdentity().safetyDataSheet() != null
				&& !contentGroup.contentIdentity().safetyDataSheet().isEmpty());
	}

}
