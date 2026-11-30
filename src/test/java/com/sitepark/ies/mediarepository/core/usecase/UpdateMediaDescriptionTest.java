package com.sitepark.ies.mediarepository.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.value.FocalPoint;
import com.sitepark.ies.mediarepository.core.domain.value.ImageDescription;
import com.sitepark.ies.mediarepository.core.domain.value.ImageMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.MediaDescription;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaAuditTrail;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import com.sitepark.ies.sharedkernel.security.Authentication;
import com.sitepark.ies.sharedkernel.security.User;
import com.sitepark.ies.sharedkernel.security.UserAuthentication;
import jakarta.inject.Provider;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateMediaDescriptionTest {

  private static final Instant NOW = Instant.parse("2026-11-30T10:00:00Z");
  private static final ImageDescription NEW_DESCRIPTION =
      new ImageDescription(
          "Title", null, "Sitepark", null, "A dog on a meadow", new FocalPoint(0.3, 0.6));
  private static final ImageMetadata IMAGE =
      new ImageMetadata("image/jpeg", 1, null, null, 800, 600, "jpeg", null);

  private MediaRepository repository;
  private AccessControl accessControl;
  private MediaAuditTrail auditTrail;
  private UpdateMediaDescription useCase;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    this.repository = mock();
    this.accessControl = mock();
    this.auditTrail = mock();
    Provider<Authentication> authentication = mock();
    User user = mock();
    when(user.id()).thenReturn("7");
    UserAuthentication auth = mock();
    when(auth.user()).thenReturn(user);
    when(authentication.get()).thenReturn(auth);
    this.useCase =
        new UpdateMediaDescription(
            this.repository,
            this.accessControl,
            this.auditTrail,
            authentication,
            Clock.fixed(NOW, ZoneOffset.UTC));
    when(this.accessControl.isMediaEditable("42")).thenReturn(true);
    when(this.repository.get("42"))
        .thenReturn(
            Optional.of(Media.builder().id("42").filename("dog.jpg").metadata(IMAGE).build()));
  }

  @Test
  void theMediumKeepsItsIdAndFileAndGetsTheNewDescription() {
    Media updated = this.useCase.updateDescription("42", NEW_DESCRIPTION);

    assertThat(updated)
        .as("same medium with the new description, changed now by the current user")
        .isEqualTo(
            Media.builder()
                .id("42")
                .filename("dog.jpg")
                .metadata(IMAGE)
                .description(NEW_DESCRIPTION)
                .changed(NOW)
                .changedBy("7")
                .build());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void theChangeIsStoredAndRecordedInTheAuditLog() {
    Media updated = this.useCase.updateDescription("42", NEW_DESCRIPTION);

    verify(this.repository).store(updated);
    verify(this.auditTrail)
        .descriptionChanged(
            Media.builder().id("42").filename("dog.jpg").metadata(IMAGE).build(), updated);
  }

  @Test
  void anUnchangedDescriptionIsNotStored() {
    this.useCase.updateDescription("42", ImageDescription.EMPTY);

    verify(this.repository, never()).store(any());
  }

  @Test
  void aMediumTheUserMayNotEditIsDenied() {
    when(this.accessControl.isMediaEditable("42")).thenReturn(false);

    assertThatThrownBy(() -> this.useCase.updateDescription("42", NEW_DESCRIPTION))
        .as("changing the description without the right is denied")
        .isInstanceOf(AccessDeniedException.class);
  }

  @Test
  void aDescriptionThatDoesNotFitTheKindIsRejected() {
    assertThatThrownBy(() -> this.useCase.updateDescription("42", MediaDescription.EMPTY))
        .as("an image needs the description of an image")
        .isInstanceOf(IllegalArgumentException.class);
  }
}
