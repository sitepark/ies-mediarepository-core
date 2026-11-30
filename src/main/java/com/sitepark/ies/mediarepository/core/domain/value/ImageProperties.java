package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The properties of a medium that is an image.
 *
 * @param width the width in pixels
 * @param height the height in pixels
 * @param format the image format, e.g. {@code jpeg}, if known
 * @param colors the characteristic colors, if analysed
 */
public record ImageProperties(
    int width, int height, @Nullable String format, @Nullable ColorSwatch colors) {

  public ImageProperties {
    if (width < 0 || height < 0) {
      throw new IllegalArgumentException("negative size " + width + "x" + height);
    }
  }
}
