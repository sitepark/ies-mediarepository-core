package com.sitepark.ies.mediarepository.core.domain.value;

import java.util.Objects;

/**
 * A file analysed and prepared for the binary store, e.g. with its scaled images.
 *
 * @param filename the name under which the file is published
 * @param metadata the technical metadata of the file
 * @param description the description read from the file (IPTC, EXIF, XMP, tags), of the kind of
 *     the file; empty if the file has none
 */
public record PreparedFile(String filename, Metadata metadata, Description description) {

  public PreparedFile {
    Objects.requireNonNull(filename, "filename is null");
    Objects.requireNonNull(metadata, "metadata is null");
    Objects.requireNonNull(description, "description is null");
    if (!description.fits(metadata.kind())) {
      throw new IllegalArgumentException(
          description.getClass().getSimpleName() + " for a file of kind " + metadata.kind());
    }
  }
}
