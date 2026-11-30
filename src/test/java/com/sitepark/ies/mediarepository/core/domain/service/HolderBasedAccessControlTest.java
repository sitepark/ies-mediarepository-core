package com.sitepark.ies.mediarepository.core.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sitepark.ies.mediarepository.core.port.HolderAccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaHolderRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HolderBasedAccessControlTest {

  private MediaHolderRepository holders;
  private HolderAccessControl holderAccess;
  private HolderBasedAccessControl accessControl;

  @BeforeEach
  void setUp() {
    this.holders = mock();
    this.holderAccess = mock();
    this.accessControl = new HolderBasedAccessControl(this.holders, this.holderAccess);
  }

  @Test
  void aMediumIsReadableIfOneOfItsHoldersIs() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1", "2"));
    when(this.holderAccess.isHolderReadable("2")).thenReturn(true);

    assertThat(this.accessControl.isMediaReadable("10")).as("readable").isTrue();
  }

  @Test
  void aMediumIsNotReadableIfNoHolderIs() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1"));

    assertThat(this.accessControl.isMediaReadable("10")).as("readable").isFalse();
  }

  @Test
  void aMediumIsEditableIfOneOfItsHoldersIsWritable() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1"));
    when(this.holderAccess.isHolderWritable("1")).thenReturn(true);

    assertThat(this.accessControl.isMediaEditable("10")).as("editable").isTrue();
  }

  @Test
  void aMediumIsNotEditableIfNoHolderIsWritable() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1"));

    assertThat(this.accessControl.isMediaEditable("10")).as("editable").isFalse();
  }

  @Test
  void aMediumIsRemovableIfItsHolderIs() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1"));
    when(this.holderAccess.isHolderRemovable("1")).thenReturn(true);

    assertThat(this.accessControl.isMediaRemovable("10")).as("removable").isTrue();
  }

  @Test
  void aMediumWithoutHolderMayBeRead() {
    when(this.holders.getHolders("10")).thenReturn(List.of());

    assertThat(this.accessControl.isMediaReadable("10")).as("readable").isTrue();
  }

  @Test
  void aMediumWithoutHolderMayBeRemoved() {
    when(this.holders.getHolders("10")).thenReturn(List.of());

    assertThat(this.accessControl.isMediaRemovable("10")).as("removable").isTrue();
  }

  @Test
  void aMediumWithoutHolderMayNotBeEdited() {
    when(this.holders.getHolders("10")).thenReturn(List.of());

    assertThat(this.accessControl.isMediaEditable("10")).as("editable").isFalse();
  }

  @Test
  void theHoldersAreReadOnce() {
    when(this.holders.getHolders("10")).thenReturn(List.of("1"));

    this.accessControl.isMediaReadable("10");
    this.accessControl.isMediaEditable("10");

    verify(this.holders, times(1)).getHolders("10");
  }
}
