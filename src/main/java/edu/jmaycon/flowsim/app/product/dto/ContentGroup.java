package edu.jmaycon.flowsim.app.product.dto;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record ContentGroup(ContentIdentity contentIdentity, List<String> articleIds) {

	@Builder
	public record ContentIdentity(UUID groupId, UUID curatedContentId, String gtin, String description,
			String manufacturer,

			Boolean needsSafetyDataSheet, String safetyDataSheet) {
	}
}
