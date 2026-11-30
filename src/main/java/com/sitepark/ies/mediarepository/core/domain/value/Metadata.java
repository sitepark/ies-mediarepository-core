package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The technical metadata of a medium: what follows from its file. As the file of a medium never
 * changes, they never change either. The kind of the metadata is the kind of the medium.
 */
public sealed interface Metadata
    permits ImageMetadata, VideoMetadata, AudioMetadata, DocumentMetadata, OtherMetadata {

  /** The MIME type of the file. */
  @Nullable String mimeType();

  /** The size of the file in bytes. */
  long size();

  /** The MD5 checksum of the file as hex string. */
  @Nullable String checksum();

  /** The name of the file as it was uploaded. */
  @Nullable String originalFilename();

  /** The kind of the medium. */
  MediaKind kind();
}
