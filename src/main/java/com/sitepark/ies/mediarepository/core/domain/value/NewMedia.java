package com.sitepark.ies.mediarepository.core.domain.value;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import java.nio.file.Path;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * A medium to create from a file that is already analysed and prepared for the binary store.
 *
 * @param media the medium with its metadata and description, without a file; without an id the
 *     repository gives it one
 * @param file the prepared file
 * @param fileVersion the version the file is stored with
 * @param holderId the element the medium is created for, if known
 */
public record NewMedia(Media media, Path file, long fileVersion, @Nullable String holderId) {

  public NewMedia {
    Objects.requireNonNull(media, "media is null");
    Objects.requireNonNull(file, "file is null");
    if (media.getFile().isPresent()) {
      throw new IllegalArgumentException("a new medium has no stored file yet");
    }
    if (fileVersion <= 0) {
      throw new IllegalArgumentException("fileVersion must be positive: " + fileVersion);
    }
  }
}
