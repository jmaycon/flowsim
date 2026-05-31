package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentGroupingEntity {

	@Id
	private UUID groupId;

	@Nullable
	private UUID curatedContentId;

	@Nullable
	private String gtin;

	private String description;

	@Nullable
	private String manufacturer;

	@Nullable
	private String safetyDataSheet;

	@NotNull
	private Boolean needsSafetyDataSheet;

}
