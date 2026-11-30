package com.sitepark.ies.mediarepository.core.domain.entity;

import com.sitepark.ies.mediarepository.core.domain.value.Description;
import com.sitepark.ies.mediarepository.core.domain.value.MediaKind;
import com.sitepark.ies.mediarepository.core.domain.value.MediaOrigin;
import com.sitepark.ies.mediarepository.core.domain.value.Metadata;
import com.sitepark.ies.mediarepository.core.domain.value.OtherMetadata;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A medium of the repository: one file with its technical {@link #getMetadata() metadata} and its
 * editorial {@link #getDescription() description}.
 *
 * <p>The file of a medium never changes, and with it its metadata; a new file is a new medium.
 * Only the description and the file name can be changed.
 */
public class Media {

  private final @Nullable String id;
  private final @Nullable StoredFile file;
  private final @Nullable String filename;
  private final Metadata metadata;
  private final Description description;
  private final @Nullable MediaOrigin origin;
  private final @Nullable Instant created;
  private final @Nullable String createdBy;
  private final @Nullable Instant changed;
  private final @Nullable String changedBy;

  protected Media(Builder builder) {
    this.id = builder.id;
    this.file = builder.file;
    this.filename = builder.filename;
    this.metadata = builder.metadata;
    this.description =
        builder.description == null
            ? Description.emptyOf(builder.metadata.kind())
            : builder.description;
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

  /** The technical metadata, which follow from the file. */
  public Metadata getMetadata() {
    return this.metadata;
  }

  /** The kind of the medium, given by its metadata. */
  public MediaKind getKind() {
    return this.metadata.kind();
  }

  /** The editorial description; an image has an {@code ImageDescription}. */
  public Description getDescription() {
    return this.description;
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

  /** The id of the user who last changed the description. */
  public Optional<String> getChangedBy() {
    return Optional.ofNullable(this.changedBy);
  }

  @Override
  public final int hashCode() {
    return Objects.hash(
        this.id,
        this.file,
        this.filename,
        this.metadata,
        this.description,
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
        && Objects.equals(this.metadata, that.metadata)
        && Objects.equals(this.description, that.description)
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
        + ", metadata="
        + this.metadata
        + ", description="
        + this.description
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

  @SuppressWarnings("PMD.TooManyMethods")
  public static class Builder {

    private @Nullable String id;
    private @Nullable StoredFile file;
    private @Nullable String filename;
    private Metadata metadata = OtherMetadata.EMPTY;
    private @Nullable Description description;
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
      this.metadata = media.metadata;
      this.description = media.description;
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

    public Builder metadata(Metadata metadata) {
      this.metadata = Objects.requireNonNull(metadata, "metadata is null");
      return this;
    }

    /** The description; without one a medium gets the empty description of its kind. */
    public Builder description(@Nullable Description description) {
      this.description = description;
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

    /**
     * Builds the medium.
     *
     * @throws IllegalStateException if the description does not fit the kind of the metadata: an
     *     image needs an {@code ImageDescription}, every other kind a {@code MediaDescription}
     */
    public Media build() {
      if (this.description != null && !this.description.fits(this.metadata.kind())) {
        throw new IllegalStateException(
            this.description.getClass().getSimpleName()
                + " for a medium of kind "
                + this.metadata.kind());
      }
      return new Media(this);
    }

    private static @Nullable String blankToNull(@Nullable String value) {
      return value == null || value.isBlank() ? null : value;
    }
  }
}
