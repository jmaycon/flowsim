package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity {

	@Id
	private UUID productId;

	@Nullable
	private String gtin;

	@Nullable
	private UUID curatedContentId;

	private String description;

	@Nullable
	private String manufacturer;

	@Nullable
	private String safetyDataSheet;

	@Nullable
	private String validationError;

	private LocalDateTime createdAt;
}
