package com.sitepark.ies.mediarepository.core.domain.value;

/**
 * The properties of a medium that is a video.
 *
 * @param width the width in pixels
 * @param height the height in pixels
 */
public record VideoProperties(int width, int height) {

  public VideoProperties {
    if (width < 0 || height < 0) {
      throw new IllegalArgumentException("negative size " + width + "x" + height);
    }
  }
}
