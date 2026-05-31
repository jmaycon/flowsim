package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.dto.ContentGroup;
import edu.jmaycon.flowsim.app.product.dto.ClassifiedCuratedContent;
import edu.jmaycon.flowsim.app.product.repositories.entity.*;
import edu.jmaycon.flowsim.app.product.event.ArticleDataClassifiedEvent;
import edu.jmaycon.flowsim.app.product.event.ArticlesGroupedEvent;
import edu.jmaycon.flowsim.app.product.event.CuratedContentClassifiedEvent;
import edu.jmaycon.flowsim.app.product.repositories.repository.ArticleGroupRepository;
import edu.jmaycon.flowsim.app.product.repositories.repository.ContentGroupingRepository;
import edu.jmaycon.flowsim.app.product.repositories.repository.CuratedGroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static edu.jmaycon.flowsim.framework.engine.ProcessingUtils.simulateProcessingTime;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class GroupingService {

	private static final double SIMILARITY_THRESHOLD = 0.9;
	private static final double GTIN_MATCH_SCORE = 2.0;

	private final LevenshteinDistance similarity = LevenshteinDistance.getDefaultInstance();

	private final ApplicationEventPublisher eventPublisher;
	private final CuratedGroupRepository curatedGroupRepository;
	private final ContentGroupingRepository contentGroupingRepository;
	private final ArticleGroupRepository articleGroupRepository;

	@EventListener
	@Async
	public void onCuratedContentClassified(CuratedContentClassifiedEvent event) {
		log.info("Received CuratedContentClassifiedEvent. Triggering internal grouping.");
		List<ClassifiedCuratedContent> curatedContents = event.data();
		curatedContents.forEach(this::saveOrUpdateGroup);

		eventPublisher.publishEvent(ArticlesGroupedEvent.builder().data(getContentGroups()).build());
	}

	@EventListener
	@Async
	public void onArticleDataClassified(ArticleDataClassifiedEvent event) {
		log.info("Received ArticleDataClassifiedEvent. Triggering internal grouping.");
		ArticleData result = event.data();
		joinGroup(result, event.needsSafetDataSheet());
		eventPublisher.publishEvent(ArticlesGroupedEvent.builder().data(getContentGroups()).build());
	}

	private void saveOrUpdateGroup(ClassifiedCuratedContent input) {
		CuratedContentEntity content = input.content();
		Optional<CuratedGroupEntity> byId = curatedGroupRepository.findById(content.getId().getTemplateId());
		if (byId.isPresent()) {
			// Update existing group
			ContentGroupingEntity group = contentGroupingRepository.findById(byId.get().getGroupId()).orElseThrow();
			group.setDescription(content.getDescription());
			group.setGtin(content.getId().getGtin());
			group.setManufacturer(content.getManufacturer());
			group.setNeedsSafetyDataSheet(input.needsSafetyDataSheet());
			group.setSafetyDataSheet(content.getSafetyDataSheet());
			contentGroupingRepository.saveAndFlush(group);
		} else {
			// Create new group
			CuratedGroupEntity cg = CuratedGroupEntity.builder().groupId(UUID.randomUUID())
					.curatedContentTemplateId(content.getId().getTemplateId()).build();
			curatedGroupRepository.save(cg);

			ContentGroupingEntity contentGrouping = ContentGroupingEntity.builder().gtin(content.getId().getGtin())
					.description(content.getDescription()).manufacturer(content.getManufacturer())
					.groupId(cg.getGroupId()).curatedContentId(cg.getCuratedContentTemplateId())
					.needsSafetyDataSheet(input.needsSafetyDataSheet()).safetyDataSheet(content.getSafetyDataSheet())
					.build();
			contentGroupingRepository.saveAndFlush(contentGrouping);

			absorbOrdinaryArticleGroups(contentGrouping);
		}
	}

	List<ContentGroup> getContentGroups() {
		List<ArticleGroupEntity> articleGroups = articleGroupRepository.findAll();
		Map<ContentGroup.ContentIdentity, List<String>> map = new LinkedHashMap<>();
		Set<UUID> groupIds = new HashSet<>();
		articleGroups.forEach(article -> {
			ContentGroupingEntity grouping = article.getContentGrouping();
			ContentGroup.ContentIdentity id = ContentGroup.ContentIdentity.builder()
					.description(grouping.getDescription()).manufacturer(grouping.getManufacturer())
					.groupId(grouping.getGroupId()).gtin(grouping.getGtin())
					.needsSafetyDataSheet(grouping.getNeedsSafetyDataSheet())
					.curatedContentId(article.getContentGrouping().getCuratedContentId())
					.safetyDataSheet(grouping.getSafetyDataSheet()).build();
			map.putIfAbsent(id, new ArrayList<>());
			map.get(id).add(article.getArticleId());
			groupIds.add(article.getGroupId());
		});

		List<ContentGroupingEntity> allGroupsWithoutArticles = contentGroupingRepository.findAll().stream()
				.filter(group -> !groupIds.contains(group.getGroupId())).toList();
		allGroupsWithoutArticles.forEach(grouping -> {
			ContentGroup.ContentIdentity id = ContentGroup.ContentIdentity.builder()
					.description(grouping.getDescription()).manufacturer(grouping.getManufacturer())
					.groupId(grouping.getGroupId()).gtin(grouping.getGtin())
					.needsSafetyDataSheet(grouping.getNeedsSafetyDataSheet())
					.curatedContentId(grouping.getCuratedContentId()).safetyDataSheet(grouping.getSafetyDataSheet())
					.build();
			map.putIfAbsent(id, new ArrayList<>());
		});

		return map.entrySet().stream().map(
				entry -> ContentGroup.builder().contentIdentity(entry.getKey()).articleIds(entry.getValue()).build())
				.toList();
	}

	private void joinGroup(ArticleData input, boolean needsSafetyDataSheet) {
		ArticleGroupEntity gp = articleGroupRepository.findById(input.getArticleId()).orElse(null);
		if (gp != null && gp.getContentGrouping().getCuratedContentId() != null) {
			log.info("Article already on best group");
			return;
		}

		List<ContentGroupingEntity> all = contentGroupingRepository.findAll();

		// Find best curated match
		ContentGroupingEntity bestCurated = findBestMatch(input,
				all.stream().filter(g -> g.getCuratedContentId() != null).toList());

		if (bestCurated != null) {
			ArticleGroupEntity articleGroup = ArticleGroupEntity.builder().articleId(input.getArticleId())
					.groupId(bestCurated.getGroupId()).build();
			articleGroupRepository.save(articleGroup);
		} else {
			// Find best ordinary match
			ContentGroupingEntity bestOrdinary = findBestMatch(input,
					all.stream().filter(g -> g.getCuratedContentId() == null).toList());

			if (bestOrdinary != null) {
				ArticleGroupEntity articleGroup = ArticleGroupEntity.builder().articleId(input.getArticleId())
						.groupId(bestOrdinary.getGroupId()).contentGrouping(bestOrdinary).build();
				articleGroupRepository.save(articleGroup);
			} else {
				// Forms NEW ordinary group
				ContentGroupingEntity cg = ContentGroupingEntity.builder().manufacturer(input.getManufacturerName())
						.gtin(input.getGtin()).description(input.getDescription()).groupId(UUID.randomUUID())
						.needsSafetyDataSheet(needsSafetyDataSheet).build();
				contentGroupingRepository.save(cg);
				ArticleGroupEntity articleGroup = ArticleGroupEntity.builder().articleId(input.getArticleId())
						.contentGrouping(cg).groupId(cg.getGroupId()).build();
				articleGroupRepository.save(articleGroup);
			}
		}
	}

	private ContentGroupingEntity findBestMatch(ArticleData input, List<ContentGroupingEntity> candidates) {
		return candidates.stream().map(cg -> new AbstractMap.SimpleEntry<>(cg, calculateMatchScore(cg, input)))
				.filter(entry -> entry.getValue() >= SIMILARITY_THRESHOLD)
				.max(Comparator.comparingDouble(Map.Entry::getValue)).map(Map.Entry::getKey).orElse(null);
	}

	private void absorbOrdinaryArticleGroups(ContentGroupingEntity contentGrouping) {
		List<ArticleGroupEntity> all = articleGroupRepository.findAll();
		List<ArticleGroupEntity> list = all.stream()
				.filter(a -> !Objects.equals(contentGrouping.getGroupId(), a.getGroupId()))
				.filter(a -> a.getContentGrouping().getCuratedContentId() == null)
				.filter(a -> calculateMatchScore(contentGrouping, a) >= SIMILARITY_THRESHOLD).toList();

		list.forEach(a -> {
			a.setGroupId(contentGrouping.getGroupId());
			a.setContentGrouping(contentGrouping);
			articleGroupRepository.save(a);
		});
	}


	private double getCrossContainmentScore(String s1, String s2, double weight) {
		if (s1 == null || s2 == null || s1.isBlank() || s2.isBlank()) {
			return 0.0;
		}
		String lower1 = s1.toLowerCase();
		String lower2 = s2.toLowerCase();
		if (lower1.contains(lower2) || lower2.contains(lower1)) {
			return weight;
		}
		return 0.0;
	}

	private double calculateMatchScore(ContentGroupingEntity cg, ArticleData article) {
		if (cg.getGtin() != null && cg.getGtin().equals(article.getGtin())) {
			return GTIN_MATCH_SCORE;
		}

		double score = 0.0;

		score += getCrossContainmentScore(cg.getGtin(), article.getDescription(), 0.8);
		score += getCrossContainmentScore(article.getGtin(), cg.getDescription(), 0.8);

		score += getCrossContainmentScore(cg.getDescription(), article.getManufacturerName(), 0.4);
		score += getCrossContainmentScore(article.getDescription(), cg.getManufacturer(), 0.4);

		// description → dominant
		score += getSimilarity(
				cg.getDescription(),
				article.getDescription(),
				1.5,  // exact
				0.7,  // containment
				1.0   // levenshtein
		);

		// manufacturer → secondary
		score += getSimilarity(
				cg.getManufacturer(),
				article.getManufacturerName(),
				1.0,
				0.4,
				0.6
		);

		return score;
	}

	private double calculateMatchScore(ContentGroupingEntity cg, ArticleGroupEntity article) {
		ContentGroupingEntity other = article.getContentGrouping();

		if (cg.getGtin() != null && cg.getGtin().equals(other.getGtin())) {
			return GTIN_MATCH_SCORE;
		}

		double score = 0.0;

		score += getCrossContainmentScore(cg.getGtin(), other.getDescription(), 0.8);
		score += getCrossContainmentScore(other.getGtin(), cg.getDescription(), 0.8);

		score += getCrossContainmentScore(cg.getDescription(), other.getManufacturer(), 0.4);
		score += getCrossContainmentScore(other.getDescription(), cg.getManufacturer(), 0.4);

		// description → dominant
		score += getSimilarity(
				cg.getDescription(),
				other.getDescription(),
				1.5,
				0.7,
				1.0
		);

		// manufacturer → secondary
		score += getSimilarity(
				cg.getManufacturer(),
				other.getManufacturer(),
				1.0,
				0.4,
				0.6
		);

		return score;
	}

	private double getSimilarity(String s1, String s2,
	                             double exactWeight,
	                             double containmentWeight,
	                             double levenshteinWeight) {
		if (s1 == null || s2 == null) {
			return 0.0;
		}

		if (Objects.equals(s1, s2)) {
			return exactWeight;
		}

		String lower1 = s1.toLowerCase();
		String lower2 = s2.toLowerCase();

		double score = 0.0;

		if (lower1.contains(lower2) || lower2.contains(lower1)) {
			score += containmentWeight;
		}

		int distance = similarity.apply(lower1, lower2);
		int maxLength = Math.max(lower1.length(), lower2.length());
		double levenshteinScore = maxLength == 0 ? 1.0 : 1.0 - ((double) distance / maxLength);

		score += levenshteinScore * levenshteinWeight;

		return score;
	}

}
