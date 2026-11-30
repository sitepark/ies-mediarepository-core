package com.sitepark.ies.mediarepository.core.usecase;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.MediaNotFoundException;
import com.sitepark.ies.mediarepository.core.domain.value.MediaMetadata;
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
 * Changes the metadata of a medium in place. The file stays the same, so the medium keeps its id
 * and every content that uses it shows the new metadata.
 */
public final class UpdateMediaMetadata {

  private final MediaRepository repository;
  private final AccessControl accessControl;
  private final MediaAuditTrail auditTrail;
  private final Provider<Authentication> authentication;
  private final Clock clock;

  @Inject
  UpdateMediaMetadata(
      MediaRepository repository,
      AccessControl accessControl,
      MediaAuditTrail auditTrail,
      Provider<Authentication> authentication) {
    this(repository, accessControl, auditTrail, authentication, Clock.systemUTC());
  }

  UpdateMediaMetadata(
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
   * Replaces the metadata of a medium.
   *
   * @param id the id of the medium
   * @param metadata the new metadata
   * @return the medium with the new metadata, unchanged if the metadata are the same
   * @throws AccessDeniedException if the current user may not edit the medium
   * @throws MediaNotFoundException if the medium does not exist
   */
  public Media updateMetadata(String id, MediaMetadata metadata) {
    if (!this.accessControl.isMediaEditable(id)) {
      throw new AccessDeniedException("Not allowed to edit media " + id);
    }
    Media before = this.repository.get(id).orElseThrow(() -> new MediaNotFoundException(id));
    if (before.getMetadata().equals(metadata)) {
      return before;
    }
    Media after =
        before.toBuilder()
            .metadata(metadata)
            .changed(Instant.now(this.clock))
            .changedBy(this.currentUserId())
            .build();
    this.repository.store(after);
    this.auditTrail.metadataChanged(before, after);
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
