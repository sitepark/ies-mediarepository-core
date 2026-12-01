package com.sitepark.ies.mediarepository.core.domain.value;

import java.util.Objects;

/**
 * A file analysed and prepared for the binary store, e.g. with its scaled images.
 *
 * @param filename the name under which the file is published
 * @param metadata the technical metadata of the file
 */
public record PreparedFile(String filename, Metadata metadata) {

  public PreparedFile {
    Objects.requireNonNull(filename, "filename is null");
    Objects.requireNonNull(metadata, "metadata is null");
  }
}
