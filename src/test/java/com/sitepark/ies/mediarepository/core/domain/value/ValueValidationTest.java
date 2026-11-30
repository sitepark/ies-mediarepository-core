package com.sitepark.ies.mediarepository.core.domain.value;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ValueValidationTest {

  @Test
  void aStoredFileCannotHaveANegativeSlot() {
    assertThatThrownBy(() -> new StoredFile(1, -2, 3, 4, 0))
        .as("the slot of a file is never negative")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aFocalPointLiesWithinTheImage() {
    assertThatThrownBy(() -> new FocalPoint(0.5, 1.5))
        .as("a focal point below the image is rejected")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void anImageCannotHaveANegativeSize() {
    assertThatThrownBy(() -> new ImageProperties(-1, 10, null, null))
        .as("an image cannot have a negative width")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aVideoCannotHaveANegativeSize() {
    assertThatThrownBy(() -> new VideoProperties(10, -1))
        .as("a video cannot have a negative height")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @SuppressWarnings("NullAway")
  void anOriginNeedsItsSystem() {
    assertThatThrownBy(() -> new MediaOrigin(null, "42", null))
        .as("an origin without the external system is rejected")
        .isInstanceOf(NullPointerException.class);
  }
}
