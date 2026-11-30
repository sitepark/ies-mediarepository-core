package com.sitepark.ies.mediarepository.core.domain.value;

import java.time.Instant;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * The external system a medium was taken from, e.g. a digital asset management.
 *
 * @param system the name of the external system
 * @param id the id of the medium in the external system
 * @param lastSynchronization when the medium was last synchronized with the external system
 */
public record MediaOrigin(String system, String id, @Nullable Instant lastSynchronization) {

  public MediaOrigin {
    Objects.requireNonNull(system, "system is null");
    Objects.requireNonNull(id, "id is null");
  }
}
