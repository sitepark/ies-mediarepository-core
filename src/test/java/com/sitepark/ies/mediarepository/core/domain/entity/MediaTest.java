package com.sitepark.ies.mediarepository.core.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jparams.verifier.tostring.ToStringVerifier;
import com.sitepark.ies.mediarepository.core.domain.value.DocumentMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.ImageDescription;
import com.sitepark.ies.mediarepository.core.domain.value.ImageMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.MediaDescription;
import com.sitepark.ies.mediarepository.core.domain.value.MediaKind;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import com.sitepark.ies.mediarepository.core.domain.value.VideoMetadata;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class MediaTest {

  private static final ImageMetadata IMAGE_METADATA =
      new ImageMetadata(
          "image/jpeg", 1234, "0123456789abcdef0123456789abcdef", null, 800, 600, "jpeg", null);

  private static Media image() {
    return Media.builder()
        .id("100560100000000042")
        .file(new StoredFile(1, 2, 3, 4, 1_700_000_000_000L))
        .filename("photo.jpg")
        .metadata(IMAGE_METADATA)
        .build();
  }

  @Test
  void testEquals() {
    EqualsVerifier.forClass(Media.class).verify();
  }

  @Test
  void testToString() {
    ToStringVerifier.forClass(Media.class).verify();
  }

  @Test
  void aNewMediumHasNoId() {
    assertThat(Media.builder().build().getId())
        .as("a medium that is not stored has no id")
        .isEmpty();
  }

  @Test
  void theKindFollowsFromTheMetadata() {
    assertThat(image().getKind()).as("a medium with image metadata").isEqualTo(MediaKind.IMAGE);
  }

  @Test
  void anImageWithoutDescriptionHasTheEmptyImageDescription() {
    assertThat(image().getDescription())
        .as("an image gets the description of an image")
        .isEqualTo(ImageDescription.EMPTY);
  }

  @Test
  void aDocumentWithoutDescriptionHasTheEmptyMediaDescription() {
    Media document =
        Media.builder()
            .metadata(new DocumentMetadata("application/pdf", 1, null, null, null))
            .build();

    assertThat(document.getDescription())
        .as("a document gets the general description")
        .isEqualTo(MediaDescription.EMPTY);
  }

  @Test
  void aDocumentCannotHaveTheDescriptionOfAnImage() {
    Media.Builder builder =
        Media.builder()
            .metadata(new DocumentMetadata("application/pdf", 1, null, null, null))
            .description(ImageDescription.EMPTY);

    assertThatThrownBy(builder::build)
        .as("alternative text and focal point only for images")
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void anImageNeedsTheDescriptionOfAnImage() {
    Media.Builder builder =
        Media.builder().metadata(IMAGE_METADATA).description(MediaDescription.EMPTY);

    assertThatThrownBy(builder::build)
        .as("an image cannot have the general description")
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void aVideoKeepsItsDimensions() {
    Media video =
        Media.builder().metadata(new VideoMetadata("video/mp4", 1, null, null, 1920, 1080)).build();

    assertThat(video.getMetadata())
        .as("a video should keep its width and height")
        .isEqualTo(new VideoMetadata("video/mp4", 1, null, null, 1920, 1080));
  }

  @Test
  void aBlankFilenameIsAbsent() {
    assertThat(Media.builder().filename(" ").build().getFilename())
        .as("a blank file name should be absent")
        .isEmpty();
  }

  @Test
  void toBuilderCopiesAllFields() {
    Media copy = image().toBuilder().filename("other.jpg").build();

    assertThat(copy)
        .as("the copy should equal the medium apart from the changed filename")
        .isEqualTo(
            Media.builder()
                .id("100560100000000042")
                .file(new StoredFile(1, 2, 3, 4, 1_700_000_000_000L))
                .filename("other.jpg")
                .metadata(IMAGE_METADATA)
                .build());
  }
}
