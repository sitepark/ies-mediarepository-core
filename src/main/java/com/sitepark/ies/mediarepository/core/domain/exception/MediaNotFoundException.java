package com.sitepark.ies.mediarepository.core.domain.exception;

import com.sitepark.ies.sharedkernel.domain.DomainException;
import java.io.Serial;

/** Thrown if a medium does not exist. */
public class MediaNotFoundException extends DomainException {

  @Serial private static final long serialVersionUID = 1L;

  private final String mediaId;

  public MediaNotFoundException(String mediaId) {
    super("medium " + mediaId + " not found");
    this.mediaId = mediaId;
  }

  public String getMediaId() {
    return this.mediaId;
  }
}
