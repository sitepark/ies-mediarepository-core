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
import com.sitepark.ies.mediarepository.core.domain.value.MediaMetadata;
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

class UpdateMediaMetadataTest {

  private static final Instant NOW = Instant.parse("2026-11-30T10:00:00Z");
  private static final MediaMetadata NEW_METADATA =
      new MediaMetadata(
          "Title", null, "A dog on a meadow", "Sitepark", new FocalPoint(0.3, 0.6), null, null);

  private MediaRepository repository;
  private AccessControl accessControl;
  private MediaAuditTrail auditTrail;
  private UpdateMediaMetadata useCase;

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
        new UpdateMediaMetadata(
            this.repository,
            this.accessControl,
            this.auditTrail,
            authentication,
            Clock.fixed(NOW, ZoneOffset.UTC));
    when(this.accessControl.isMediaEditable("42")).thenReturn(true);
    when(this.repository.get("42"))
        .thenReturn(Optional.of(Media.builder().id("42").filename("dog.jpg").build()));
  }

  @Test
  void theMediumKeepsItsIdAndFileAndGetsTheNewMetadata() {
    Media updated = this.useCase.updateMetadata("42", NEW_METADATA);

    assertThat(updated)
        .as("same medium with the new metadata, changed now by the current user")
        .isEqualTo(
            Media.builder()
                .id("42")
                .filename("dog.jpg")
                .metadata(NEW_METADATA)
                .changed(NOW)
                .changedBy("7")
                .build());
  }

  @Test
  @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
  void theChangeIsStoredAndRecordedInTheAuditLog() {
    Media updated = this.useCase.updateMetadata("42", NEW_METADATA);

    verify(this.repository).store(updated);
    verify(this.auditTrail)
        .metadataChanged(Media.builder().id("42").filename("dog.jpg").build(), updated);
  }

  @Test
  void unchangedMetadataAreNotStored() {
    this.useCase.updateMetadata("42", MediaMetadata.EMPTY);

    verify(this.repository, never()).store(any());
  }

  @Test
  void aMediumTheUserMayNotEditIsDenied() {
    when(this.accessControl.isMediaEditable("42")).thenReturn(false);

    assertThatThrownBy(() -> this.useCase.updateMetadata("42", NEW_METADATA))
        .as("changing the metadata without the right is denied")
        .isInstanceOf(AccessDeniedException.class);
  }
}
