package com.sitepark.ies.mediarepository.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.MediaNotFoundException;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetMediaTest {

  private MediaRepository repository;
  private AccessControl accessControl;
  private GetMedia getMedia;

  @BeforeEach
  void setUp() {
    this.repository = mock();
    this.accessControl = mock();
    this.getMedia = new GetMedia(this.repository, this.accessControl);
  }

  @Test
  void aReadableMediumIsReturned() {
    Media media = Media.builder().id("42").build();
    when(this.accessControl.isMediaReadable("42")).thenReturn(true);
    when(this.repository.get("42")).thenReturn(Optional.of(media));

    assertThat(this.getMedia.getMedia("42")).as("the stored medium").isEqualTo(media);
  }

  @Test
  void aMediumTheUserMayNotReadIsDenied() {
    when(this.accessControl.isMediaReadable("42")).thenReturn(false);

    assertThatThrownBy(() -> this.getMedia.getMedia("42"))
        .as("reading without the right is denied")
        .isInstanceOf(AccessDeniedException.class);
  }

  @Test
  void aMissingMediumIsNotFound() {
    when(this.accessControl.isMediaReadable("42")).thenReturn(true);
    when(this.repository.get("42")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> this.getMedia.getMedia("42"))
        .as("a medium that does not exist")
        .isInstanceOf(MediaNotFoundException.class);
  }
}
