package com.sitepark.ies.mediarepository.core.usecase;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.MediaNotFoundException;
import com.sitepark.ies.mediarepository.core.domain.value.Description;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaAuditTrail;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import com.sitepark.ies.sharedkernel.security.Authentication;
import com.sitepark.ies.sharedkernel.security.UserAuthentication;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import java.time.Clock;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * Changes the description of a medium in place. The file stays the same, so the medium keeps its id
 * and every content that uses it shows the new description.
 */
public final class UpdateMediaDescription {

  private final MediaRepository repository;
  private final AccessControl accessControl;
  private final MediaAuditTrail auditTrail;
  private final Provider<Authentication> authentication;
  private final Clock clock;

  @Inject
  UpdateMediaDescription(
      MediaRepository repository,
      AccessControl accessControl,
      MediaAuditTrail auditTrail,
      Provider<Authentication> authentication) {
    this(repository, accessControl, auditTrail, authentication, Clock.systemUTC());
  }

  UpdateMediaDescription(
      MediaRepository repository,
      AccessControl accessControl,
      MediaAuditTrail auditTrail,
      Provider<Authentication> authentication,
      Clock clock) {
    this.repository = repository;
    this.accessControl = accessControl;
    this.auditTrail = auditTrail;
    this.authentication = authentication;
    this.clock = clock;
  }

  /**
   * Replaces the description of a medium.
   *
   * @param id the id of the medium
   * @param description the new description, an {@code ImageDescription} for an image
   * @return the medium with the new description, unchanged if the description is the same
   * @throws AccessDeniedException if the current user may not edit the medium
   * @throws MediaNotFoundException if the medium does not exist
   * @throws IllegalArgumentException if the description does not fit the kind of the medium
   */
  public Media updateDescription(String id, Description description) {
    if (!this.accessControl.isMediaEditable(id)) {
      throw new AccessDeniedException("Not allowed to edit media " + id);
    }
    Media before = this.repository.get(id).orElseThrow(() -> new MediaNotFoundException(id));
    if (!description.fits(before.getKind())) {
      throw new IllegalArgumentException(
          description.getClass().getSimpleName()
              + " for media "
              + id
              + " of kind "
              + before.getKind());
    }
    if (before.getDescription().equals(description)) {
      return before;
    }
    Media after =
        before.toBuilder()
            .description(description)
            .changed(Instant.now(this.clock))
            .changedBy(this.currentUserId())
            .build();
    this.repository.store(after);
    this.auditTrail.descriptionChanged(before, after);
    return after;
  }

  private @Nullable String currentUserId() {
    Authentication auth = this.authentication.get();
    if (auth instanceof UserAuthentication user) {
      return user.user().id();
    }
    return null;
  }
}
