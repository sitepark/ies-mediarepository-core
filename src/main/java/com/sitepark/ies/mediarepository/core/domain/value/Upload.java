package com.sitepark.ies.mediarepository.core.domain.value;

import java.nio.file.Path;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * A file a user has uploaded and that is not a medium yet. It becomes one when it is linked with an
 * element, e.g. when an article that refers to the upload is saved.
 *
 * @param file the uploaded file
 * @param originalFilename the name of the file as it was uploaded
 * @param description the description given with the upload, if any; values it lacks are read
 *     from the file
 */
public record Upload(Path file, String originalFilename, @Nullable Description description) {

  public Upload {
    Objects.requireNonNull(file, "file is null");
    Objects.requireNonNull(originalFilename, "originalFilename is null");
  }
}
