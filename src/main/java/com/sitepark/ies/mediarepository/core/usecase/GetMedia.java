package com.sitepark.ies.mediarepository.core.usecase;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.MediaNotFoundException;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import jakarta.inject.Inject;

/** Reads a medium. */
public final class GetMedia {

  private final MediaRepository repository;
  private final AccessControl accessControl;

  @Inject
  GetMedia(MediaRepository repository, AccessControl accessControl) {
    this.repository = repository;
    this.accessControl = accessControl;
  }

  /**
   * Reads a medium.
   *
   * @param id the id of the medium
   * @return the medium
   * @throws AccessDeniedException if the current user may not read the medium
   * @throws MediaNotFoundException if the medium does not exist
   */
  public Media getMedia(String id) {
    if (!this.accessControl.isMediaReadable(id)) {
      throw new AccessDeniedException("Not allowed to read media " + id);
    }
    return this.repository.get(id).orElseThrow(() -> new MediaNotFoundException(id));
  }
}
