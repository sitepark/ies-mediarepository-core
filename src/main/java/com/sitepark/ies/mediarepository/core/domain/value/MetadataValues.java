package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/** The checks and normalizations shared by the kinds of {@link Metadata}. */
final class MetadataValues {

  private MetadataValues() {}

  /** Rejects a negative size of the file. */
  static void checkSize(long size) {
    if (size < 0) {
      throw new IllegalArgumentException("negative size " + size);
    }
  }

  /** Rejects a negative width or height. */
  static void checkDimensions(int width, int height) {
    if (width < 0 || height < 0) {
      throw new IllegalArgumentException("negative dimensions " + width + "x" + height);
    }
  }

  /** A blank text as absent. */
  static @Nullable String blankToNull(@Nullable String value) {
    return value == null || value.isBlank() ? null : value;
  }
}
