package com.sitepark.ies.mediarepository.core.domain.exception;

import com.sitepark.ies.sharedkernel.domain.DomainException;
import java.io.Serial;

/** Thrown if an upload does not exist, is not one of the current user or was already used. */
public class UploadNotFoundException extends DomainException {

  @Serial private static final long serialVersionUID = 1L;

  private final String uploadId;

  public UploadNotFoundException(String uploadId) {
    super("upload " + uploadId + " not found");
    this.uploadId = uploadId;
  }

  public String getUploadId() {
    return this.uploadId;
  }
}
