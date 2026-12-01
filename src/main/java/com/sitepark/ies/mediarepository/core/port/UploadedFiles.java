package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.value.Upload;
import java.util.Optional;

/** Port to the files the current user has uploaded and that are not media yet. */
public interface UploadedFiles {

  /**
   * The upload of the current user with the given id.
   *
   * @param uploadId the id of the upload
   * @return the upload, empty if there is none of the current user
   */
  Optional<Upload> get(String uploadId);

  /**
   * Removes an upload after it became a medium; it cannot be used a second time.
   *
   * @param uploadId the id of the upload
   */
  void consume(String uploadId);
}
