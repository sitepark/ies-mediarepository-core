package com.sitepark.ies.mediarepository.core.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jparams.verifier.tostring.ToStringVerifier;
import com.sitepark.ies.mediarepository.core.domain.value.ImageProperties;
import com.sitepark.ies.mediarepository.core.domain.value.MediaKind;
import com.sitepark.ies.mediarepository.core.domain.value.MediaMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import com.sitepark.ies.mediarepository.core.domain.value.VideoProperties;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class MediaTest {

  private static Media image() {
    return Media.builder()
        .id("100560100000000042")
        .file(new StoredFile(1, 2, 3, 4, 1_700_000_000_000L))
        .filename("photo.jpg")
        .mimeType("image/jpeg")
        .size(1234)
        .checksum("0123456789abcdef0123456789abcdef")
        .kind(MediaKind.IMAGE)
        .image(new ImageProperties(800, 600, "jpeg", null))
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
  void aMediumWithoutMetadataHasTheEmptyMetadata() {
    assertThat(Media.builder().build().getMetadata())
        .as("a medium without metadata has the empty metadata")
        .isEqualTo(MediaMetadata.EMPTY);
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void blankTextsAreNormalizedToAbsent() {
    Media media = Media.builder().filename(" ").mimeType("").checksum("  ").build();

    assertThat(media)
        .as("blank filename, MIME type and checksum should be absent")
        .isEqualTo(Media.builder().build());
  }

  @Test
  void onlyAnImageHasImageProperties() {
    Media.Builder builder =
        Media.builder().kind(MediaKind.DOCUMENT).image(new ImageProperties(1, 1, null, null));

    assertThatThrownBy(builder::build)
        .as("a document cannot have the size of an image")
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void onlyAVideoHasVideoProperties() {
    Media.Builder builder = Media.builder().kind(MediaKind.IMAGE).video(new VideoProperties(1, 1));

    assertThatThrownBy(builder::build)
        .as("an image cannot have the size of a video")
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void aVideoKeepsItsSize() {
    Media video =
        Media.builder().kind(MediaKind.VIDEO).video(new VideoProperties(1920, 1080)).build();

    assertThat(video.getVideo())
        .as("a video should keep its width and height")
        .contains(new VideoProperties(1920, 1080));
  }

  @Test
  void aNegativeSizeIsRejected() {
    assertThatThrownBy(() -> Media.builder().size(-1))
        .as("a file cannot have a negative size")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void toBuilderCopiesAllFields() {
    Media media = image();

    Media copy = media.toBuilder().filename("other.jpg").build();

    assertThat(copy)
        .as("the copy should equal the medium apart from the changed filename")
        .isEqualTo(
            Media.builder()
                .id("100560100000000042")
                .file(new StoredFile(1, 2, 3, 4, 1_700_000_000_000L))
                .filename("other.jpg")
                .mimeType("image/jpeg")
                .size(1234)
                .checksum("0123456789abcdef0123456789abcdef")
                .kind(MediaKind.IMAGE)
                .image(new ImageProperties(800, 600, "jpeg", null))
                .build());
  }
}
