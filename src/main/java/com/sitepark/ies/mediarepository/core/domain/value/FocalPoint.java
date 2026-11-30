package com.sitepark.ies.mediarepository.core.domain.value;

/**
 * The point of an image that stays visible when the image is cropped, relative to its size.
 *
 * @param x the horizontal position, from 0 (left) to 1 (right)
 * @param y the vertical position, from 0 (top) to 1 (bottom)
 */
public record FocalPoint(double x, double y) {

  public FocalPoint {
    if (!isRelative(x) || !isRelative(y)) {
      throw new IllegalArgumentException("focal point out of range: " + x + ", " + y);
    }
  }

  private static boolean isRelative(double value) {
    return value >= 0 && value <= 1;
  }
}
