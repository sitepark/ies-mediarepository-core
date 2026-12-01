package com.sitepark.ies.mediarepository.core.domain.value;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import java.nio.file.Path;
import java.util.List;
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
    assertThatThrownBy(() -> new ImageMetadata(null, 0, null, null, -1, 10, null, null))
        .as("an image cannot have a negative width")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aVideoCannotHaveANegativeSize() {
    assertThatThrownBy(() -> new VideoMetadata(null, 0, null, null, 10, -1))
        .as("a video cannot have a negative height")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aFileCannotHaveANegativeSize() {
    assertThatThrownBy(() -> new DocumentMetadata(null, -1, null, null, null))
        .as("a file cannot have a negative size")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void blankTextsOfTheMetadataAreAbsent() {
    assertThat(new OtherMetadata(" ", 0, "", "  "))
        .as("blank MIME type, checksum and original file name should be absent")
        .isEqualTo(OtherMetadata.EMPTY);
  }

  @Test
  void eachMetadataHasItsKind() {
    assertThat(
            List.of(
                new ImageMetadata(null, 0, null, null, 0, 0, null, null).kind(),
                new VideoMetadata(null, 0, null, null, 0, 0).kind(),
                new AudioMetadata(null, 0, null, null).kind(),
                new DocumentMetadata(null, 0, null, null, null).kind(),
                OtherMetadata.EMPTY.kind()))
        .as("the kind of each metadata")
        .containsExactly(
            MediaKind.IMAGE, MediaKind.VIDEO, MediaKind.AUDIO, MediaKind.DOCUMENT, MediaKind.OTHER);
  }

  @Test
  @SuppressWarnings("NullAway")
  void anOriginNeedsItsSystem() {
    assertThatThrownBy(() -> new MediaOrigin(null, "42", null))
        .as("an origin without the external system is rejected")
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void aNewMediumHasNoStoredFileYet() {
    Media stored = Media.builder().id("1").file(new StoredFile(0, 0, 0, 1, 5)).build();
    assertThatThrownBy(() -> new NewMedia(stored, Path.of("/upload/a"), 5, null))
        .as("a medium with a place in the store is not new")
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aNewMediumNeedsAPositiveFileVersion() {
    assertThatThrownBy(() -> new NewMedia(Media.builder().build(), Path.of("/upload/a"), 0, null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aGivenDescriptionIsCompletedByTheDefaults() {
    ImageDescription given = new ImageDescription(null, "Given", null, null, "Alt", null);
    ImageDescription fromFile =
        new ImageDescription(
            "Title",
            "From file",
            "Copyright",
            "trainedAlgorithmicMedia",
            null,
            new FocalPoint(0.5, 0.5));
    assertThat(given.withDefaults(fromFile))
        .as("given values win, missing ones come from the file")
        .isEqualTo(
            new ImageDescription(
                "Title",
                "Given",
                "Copyright",
                "trainedAlgorithmicMedia",
                "Alt",
                new FocalPoint(0.5, 0.5)));
  }

  @Test
  void aMediaDescriptionIsCompletedByTheDefaults() {
    assertThat(
            new MediaDescription("Given", null, null, null)
                .withDefaults(new MediaDescription("Title", "From file", null, null)))
        .isEqualTo(new MediaDescription("Given", "From file", null, null));
  }

  @Test
  void aPreparedFileHasADescriptionOfItsKind() {
    ImageMetadata image = new ImageMetadata("image/jpeg", 1, null, null, 1, 1, "jpeg", null);
    assertThatThrownBy(() -> new PreparedFile("a.jpg", image, MediaDescription.EMPTY))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
