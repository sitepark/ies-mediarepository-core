package com.sitepark.ies.mediarepository.core.domain.value;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * The technical metadata of a document.
 *
 * @param mimeType the MIME type of the file
 * @param size the size of the file in bytes
 * @param checksum the MD5 checksum of the file as hex string
 * @param originalFilename the name of the file as it was uploaded
 * @param lastModified when the document was last modified, as the file records it
 */
public record DocumentMetadata(
    @Nullable String mimeType,
    long size,
    @Nullable String checksum,
    @Nullable String originalFilename,
    @Nullable Instant lastModified)
    implements Metadata {

  public DocumentMetadata {
    MetadataValues.checkSize(size);
    mimeType = MetadataValues.blankToNull(mimeType);
    checksum = MetadataValues.blankToNull(checksum);
    originalFilename = MetadataValues.blankToNull(originalFilename);
  }

  @Override
  public MediaKind kind() {
    return MediaKind.DOCUMENT;
  }
}
