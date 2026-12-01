package com.sitepark.ies.mediarepository.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.UploadNotFoundException;
import com.sitepark.ies.mediarepository.core.domain.value.ImageDescription;
import com.sitepark.ies.mediarepository.core.domain.value.ImageMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.MediaDescription;
import com.sitepark.ies.mediarepository.core.domain.value.NewMedia;
import com.sitepark.ies.mediarepository.core.domain.value.PreparedFile;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import com.sitepark.ies.mediarepository.core.domain.value.Upload;
import com.sitepark.ies.mediarepository.core.port.MediaAuditTrail;
import com.sitepark.ies.mediarepository.core.port.MediaFileAnalyzer;
import com.sitepark.ies.mediarepository.core.port.MediaFileStore;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.mediarepository.core.port.UploadedFiles;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import com.sitepark.ies.sharedkernel.security.Authentication;
import com.sitepark.ies.sharedkernel.security.User;
import com.sitepark.ies.sharedkernel.security.UserAuthentication;
import jakarta.inject.Provider;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("PMD.ExcessiveImports")
class CreateMediaTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  private static final ImageMetadata IMAGE =
      new ImageMetadata("image/jpeg", 1, "abc", "Dog.JPG", 800, 600, "jpeg", null);
  private static final ImageDescription FROM_FILE =
      new ImageDescription("Dog", "A dog from IPTC", "Photographer", null, null, null);
  private static final Path FILE = Path.of("/upload/mediaio-1.jpg");

  private MediaRepository repository;
  private MediaFileStore fileStore;
  private MediaFileAnalyzer analyzer;
  private UploadedFiles uploads;
  private MediaAuditTrail auditTrail;
  private Provider<Authentication> authentication;
  private CreateMedia useCase;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    this.repository = mock();
    this.fileStore = mock();
    this.analyzer = mock();
    this.uploads = mock();
    this.auditTrail = mock();
    this.authentication = mock();
    User user = mock();
    when(user.id()).thenReturn("7");
    UserAuthentication auth = mock();
    when(auth.user()).thenReturn(user);
    when(this.authentication.get()).thenReturn(auth);
    when(this.repository.create(any(), anyLong()))
        .thenAnswer(
            call -> {
              Media media = call.getArgument(0);
              return media.toBuilder()
                  .id(media.getId().orElse("42"))
                  .file(place(call.getArgument(1)))
                  .build();
            });
    this.useCase =
        new CreateMedia(
            this.repository,
            this.fileStore,
            this.analyzer,
            this.uploads,
            this.auditTrail,
            this.authentication,
            Clock.fixed(NOW, ZoneOffset.UTC));
  }

  private void givenAnImageUpload(ImageDescription description) {
    when(this.uploads.get("u1")).thenReturn(Optional.of(new Upload(FILE, "Dog.JPG", description)));
    when(this.analyzer.prepare(FILE, "Dog.JPG"))
        .thenReturn(new PreparedFile("dog.jpg", IMAGE, FROM_FILE));
  }

  private static StoredFile place(long version) {
    return new StoredFile(0, 1, 2, 3, version);
  }

  private static NewMedia newImage(long fileVersion) {
    return new NewMedia(
        Media.builder().id("4711").filename("dog.jpg").metadata(IMAGE).build(),
        FILE,
        fileVersion,
        "100");
  }

  @Test
  void createsTheMediumWithCreatorAndPutsItsFile() {
    Media created = this.useCase.create(newImage(5));

    assertThat(created)
        .as("medium with its given id, its place and created now by the current user")
        .isEqualTo(
            Media.builder()
                .id("4711")
                .file(place(5))
                .filename("dog.jpg")
                .metadata(IMAGE)
                .created(NOW)
                .createdBy("7")
                .changed(NOW)
                .changedBy("7")
                .build());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void theFileIsPutAndTheCreationRecorded() {
    Media created = this.useCase.create(newImage(5));

    verify(this.fileStore).put(place(5), FILE);
    verify(this.auditTrail).created(created, "100");
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void aFailedPutRemovesTheMediumAgain() {
    doThrow(new UncheckedIOException(new java.io.IOException("disk full")))
        .when(this.fileStore)
        .put(any(), any());

    assertThatThrownBy(() -> this.useCase.create(newImage(5)))
        .isInstanceOf(UncheckedIOException.class);
    verify(this.repository).remove("4711");
    verify(this.auditTrail, never()).created(any(), any());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void withoutAuthenticationNoMediumIsCreated() {
    when(this.authentication.get()).thenReturn(null);

    assertThatThrownBy(() -> this.useCase.create(newImage(5)))
        .isInstanceOf(AccessDeniedException.class);
    verify(this.repository, never()).create(any(), anyLong());
  }

  @Test
  void anUploadBecomesAMediumWithItsDescriptionCompletedFromTheFile() {
    this.givenAnImageUpload(new ImageDescription(null, null, "Sitepark", null, "A dog", null));

    Media created = this.useCase.createFromUpload("u1", "100");

    assertThat(created)
        .as(
            "new medium with the repository's id and the upload's description, completed from the"
                + " file")
        .isEqualTo(
            Media.builder()
                .id("42")
                .file(place(NOW.toEpochMilli()))
                .filename("dog.jpg")
                .metadata(IMAGE)
                .description(
                    new ImageDescription("Dog", "A dog from IPTC", "Sitepark", null, "A dog", null))
                .created(NOW)
                .createdBy("7")
                .changed(NOW)
                .changedBy("7")
                .build());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void anUploadIsPutAndUsedUp() {
    this.givenAnImageUpload(null);

    this.useCase.createFromUpload("u1", "100");

    verify(this.fileStore).put(place(NOW.toEpochMilli()), FILE);
    verify(this.uploads).consume("u1");
  }

  @Test
  void withoutAGivenDescriptionTheOneOfTheFileIsTaken() {
    this.givenAnImageUpload(null);

    Media created = this.useCase.createFromUpload("u1", "100");

    assertThat(created.getDescription()).isEqualTo(FROM_FILE);
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void anUnknownUploadIsRejected() {
    when(this.uploads.get("u1")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> this.useCase.createFromUpload("u1", "100"))
        .isInstanceOf(UploadNotFoundException.class);
    verify(this.repository, never()).create(any(), anyLong());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void aDescriptionNotFittingTheFileIsRejected() {
    when(this.uploads.get("u1"))
        .thenReturn(
            Optional.of(
                new Upload(FILE, "Dog.JPG", new MediaDescription("Title", null, null, null))));
    when(this.analyzer.prepare(FILE, "Dog.JPG"))
        .thenReturn(new PreparedFile("dog.jpg", IMAGE, FROM_FILE));

    assertThatThrownBy(() -> this.useCase.createFromUpload("u1", "100"))
        .isInstanceOf(IllegalArgumentException.class);
    verify(this.repository, never()).create(any(), anyLong());
    verify(this.uploads, never()).consume(anyString());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void aFailedCreationKeepsTheUpload() {
    this.givenAnImageUpload(null);
    doThrow(new UncheckedIOException(new java.io.IOException("disk full")))
        .when(this.fileStore)
        .put(any(), any());

    assertThatThrownBy(() -> this.useCase.createFromUpload("u1", "100"))
        .isInstanceOf(UncheckedIOException.class);
    verify(this.uploads, never()).consume(anyString());
  }
}
