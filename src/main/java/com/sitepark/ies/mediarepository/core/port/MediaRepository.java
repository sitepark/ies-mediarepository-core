package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.entity.MediaReference;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Interface of the media repository that defines all the methods required for the use cases.
 */
public interface MediaRepository {

  Optional<Media> get(String mediaId);

  /** The media with the given ids that exist, in no particular order. */
  List<Media> getAll(Collection<String> mediaIds);

  /** Stores a medium that has an id, as a new one or replacing the stored one. */
  void store(Media media);

  void addReference(MediaReference reference);

  void remove(String mediaId);

  void removeReferencesUsedBy(String usedBy);

  List<MediaReference> getReferencesUsedBy(String usedBy);

  List<MediaReference> getReferencesByMedia(String mediaId);
}
