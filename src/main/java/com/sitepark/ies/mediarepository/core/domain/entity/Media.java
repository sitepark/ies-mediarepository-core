package com.sitepark.ies.mediarepository.core.domain.entity;

import com.sitepark.ies.mediarepository.core.domain.value.ImageProperties;
import com.sitepark.ies.mediarepository.core.domain.value.MediaKind;
import com.sitepark.ies.mediarepository.core.domain.value.MediaMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.MediaOrigin;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import com.sitepark.ies.mediarepository.core.domain.value.VideoProperties;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A medium of the repository: one file with its properties and descriptive metadata.
 *
 * <p>The file of a medium never changes; a new file is a new medium. Only the {@link
 * #getMetadata() metadata} can be changed.
 */
@SuppressWarnings("PMD.DataClass")
public class Media {

  private final @Nullable String id;
  private final @Nullable StoredFile file;
  private final @Nullable String filename;
  private final @Nullable String originalFilename;
  private final @Nullable String mimeType;
  private final long size;
  private final @Nullable String checksum;
  private final MediaKind kind;
  private final @Nullable ImageProperties image;
  private final @Nullable VideoProperties video;
  private final MediaMetadata metadata;
  private final @Nullable MediaOrigin origin;
  private final @Nullable Instant created;
  private final @Nullable String createdBy;
  private final @Nullable Instant changed;
  private final @Nullable String changedBy;

  protected Media(Builder builder) {
    this.id = builder.id;
    this.file = builder.file;
    this.filename = builder.filename;
    this.originalFilename = builder.originalFilename;
    this.mimeType = builder.mimeType;
    this.size = builder.size;
    this.checksum = builder.checksum;
    this.kind = builder.kind;
    this.image = builder.image;
    this.video = builder.video;
    this.metadata = builder.metadata;
    this.origin = builder.origin;
    this.created = builder.created;
    this.createdBy = builder.createdBy;
    this.changed = builder.changed;
    this.changedBy = builder.changedBy;
  }

  public Optional<String> getId() {
    return Optional.ofNullable(this.id);
  }

  /** The place of the file in the binary store, empty while the medium is not stored. */
  public Optional<StoredFile> getFile() {
    return Optional.ofNullable(this.file);
  }

  /** The name of the file as it is published. */
  public Optional<String> getFilename() {
    return Optional.ofNullable(this.filename);
  }

  /** The name of the file as it was uploaded. */
  public Optional<String> getOriginalFilename() {
    return Optional.ofNullable(this.originalFilename);
  }

  public Optional<String> getMimeType() {
    return Optional.ofNullable(this.mimeType);
  }

  /** The size of the file in bytes. */
  public long getSize() {
    return this.size;
  }

  /** The MD5 checksum of the file as hex string. */
  public Optional<String> getChecksum() {
    return Optional.ofNullable(this.checksum);
  }

  public MediaKind getKind() {
    return this.kind;
  }

  /** The properties of an image, empty for other kinds of media. */
  public Optional<ImageProperties> getImage() {
    return Optional.ofNullable(this.image);
  }

  /** The properties of a video, empty for other kinds of media. */
  public Optional<VideoProperties> getVideo() {
    return Optional.ofNullable(this.video);
  }

  public MediaMetadata getMetadata() {
    return this.metadata;
  }

  /** The external system the medium was taken from, if any. */
  public Optional<MediaOrigin> getOrigin() {
    return Optional.ofNullable(this.origin);
  }

  public Optional<Instant> getCreated() {
    return Optional.ofNullable(this.created);
  }

  /** The id of the user who created the medium. */
  public Optional<String> getCreatedBy() {
    return Optional.ofNullable(this.createdBy);
  }

  public Optional<Instant> getChanged() {
    return Optional.ofNullable(this.changed);
  }

  /** The id of the user who last changed the metadata. */
  public Optional<String> getChangedBy() {
    return Optional.ofNullable(this.changedBy);
  }

  @Override
  public final int hashCode() {
    return Objects.hash(
        this.id,
        this.file,
        this.filename,
        this.originalFilename,
        this.mimeType,
        this.size,
        this.checksum,
        this.kind,
        this.image,
        this.video,
        this.metadata,
        this.origin,
        this.created,
        this.createdBy,
        this.changed,
        this.changedBy);
  }

  @Override
  public final boolean equals(Object o) {
    return (o instanceof Media that)
        && Objects.equals(this.id, that.id)
        && Objects.equals(this.file, that.file)
        && Objects.equals(this.filename, that.filename)
        && Objects.equals(this.originalFilename, that.originalFilename)
        && Objects.equals(this.mimeType, that.mimeType)
        && this.size == that.size
        && Objects.equals(this.checksum, that.checksum)
        && this.kind == that.kind
        && Objects.equals(this.image, that.image)
        && Objects.equals(this.video, that.video)
        && Objects.equals(this.metadata, that.metadata)
        && Objects.equals(this.origin, that.origin)
        && Objects.equals(this.created, that.created)
        && Objects.equals(this.createdBy, that.createdBy)
        && Objects.equals(this.changed, that.changed)
        && Objects.equals(this.changedBy, that.changedBy);
  }

  @Override
  public String toString() {
    return "Media{id="
        + this.id
        + ", file="
        + this.file
        + ", filename="
        + this.filename
        + ", originalFilename="
        + this.originalFilename
        + ", mimeType="
        + this.mimeType
        + ", size="
        + this.size
        + ", checksum="
        + this.checksum
        + ", kind="
        + this.kind
        + ", image="
        + this.image
        + ", video="
        + this.video
        + ", metadata="
        + this.metadata
        + ", origin="
        + this.origin
        + ", created="
        + this.created
        + ", createdBy="
        + this.createdBy
        + ", changed="
        + this.changed
        + ", changedBy="
        + this.changedBy
        + "}";
  }

  public static Builder builder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  @SuppressWarnings({"PMD.TooManyMethods", "PMD.TooManyFields"})
  public static class Builder {

    private @Nullable String id;
    private @Nullable StoredFile file;
    private @Nullable String filename;
    private @Nullable String originalFilename;
    private @Nullable String mimeType;
    private long size;
    private @Nullable String checksum;
    private MediaKind kind = MediaKind.OTHER;
    private @Nullable ImageProperties image;
    private @Nullable VideoProperties video;
    private MediaMetadata metadata = MediaMetadata.EMPTY;
    private @Nullable MediaOrigin origin;
    private @Nullable Instant created;
    private @Nullable String createdBy;
    private @Nullable Instant changed;
    private @Nullable String changedBy;

    protected Builder() {}

    protected Builder(Media media) {
      this.id = media.id;
      this.file = media.file;
      this.filename = media.filename;
      this.originalFilename = media.originalFilename;
      this.mimeType = media.mimeType;
      this.size = media.size;
      this.checksum = media.checksum;
      this.kind = media.kind;
      this.image = media.image;
      this.video = media.video;
      this.metadata = media.metadata;
      this.origin = media.origin;
      this.created = media.created;
      this.createdBy = media.createdBy;
      this.changed = media.changed;
      this.changedBy = media.changedBy;
    }

    public Builder id(String id) {
      this.id = Objects.requireNonNull(id, "id is null");
      return this;
    }

    public Builder file(@Nullable StoredFile file) {
      this.file = file;
      return this;
    }

    public Builder filename(@Nullable String filename) {
      this.filename = blankToNull(filename);
      return this;
    }

    public Builder originalFilename(@Nullable String originalFilename) {
      this.originalFilename = blankToNull(originalFilename);
      return this;
    }

    public Builder mimeType(@Nullable String mimeType) {
      this.mimeType = blankToNull(mimeType);
      return this;
    }

    public Builder size(long size) {
      if (size < 0) {
        throw new IllegalArgumentException("negative size " + size);
      }
      this.size = size;
      return this;
    }

    public Builder checksum(@Nullable String checksum) {
      this.checksum = blankToNull(checksum);
      return this;
    }

    public Builder kind(MediaKind kind) {
      this.kind = Objects.requireNonNull(kind, "kind is null");
      return this;
    }

    public Builder image(@Nullable ImageProperties image) {
      this.image = image;
      return this;
    }

    public Builder video(@Nullable VideoProperties video) {
      this.video = video;
      return this;
    }

    public Builder metadata(MediaMetadata metadata) {
      this.metadata = Objects.requireNonNull(metadata, "metadata is null");
      return this;
    }

    public Builder origin(@Nullable MediaOrigin origin) {
      this.origin = origin;
      return this;
    }

    public Builder created(@Nullable Instant created) {
      this.created = created;
      return this;
    }

    public Builder createdBy(@Nullable String createdBy) {
      this.createdBy = blankToNull(createdBy);
      return this;
    }

    public Builder changed(@Nullable Instant changed) {
      this.changed = changed;
      return this;
    }

    public Builder changedBy(@Nullable String changedBy) {
      this.changedBy = blankToNull(changedBy);
      return this;
    }

    public Media build() {
      if (this.image != null && this.kind != MediaKind.IMAGE) {
        throw new IllegalStateException("image properties for a medium of kind " + this.kind);
      }
      if (this.video != null && this.kind != MediaKind.VIDEO) {
        throw new IllegalStateException("video properties for a medium of kind " + this.kind);
      }
      return new Media(this);
    }

    private static @Nullable String blankToNull(@Nullable String value) {
      return value == null || value.isBlank() ? null : value;
    }
  }
}
