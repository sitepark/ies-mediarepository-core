package com.sitepark.ies.mediarepository.core.usecase;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Reads several media at once. */
public final class GetMediaList {

  private final MediaRepository repository;
  private final AccessControl accessControl;

  @Inject
  GetMediaList(MediaRepository repository, AccessControl accessControl) {
    this.repository = repository;
    this.accessControl = accessControl;
  }

  /**
   * Reads the media with the given ids.
   *
   * @param ids the ids of the media
   * @return the media that exist and that the current user may read, in the order of the ids
   */
  public List<Media> getMediaList(Collection<String> ids) {
    List<String> readable =
        ids.stream().distinct().filter(this.accessControl::isMediaReadable).toList();
    if (readable.isEmpty()) {
      return List.of();
    }
    Map<String, Media> byId =
        this.repository.getAll(readable).stream()
            .filter(media -> media.getId().isPresent())
            .collect(
                Collectors.toMap(
                    media -> media.getId().orElseThrow(), Function.identity(), (a, b) -> a));
    List<Media> result = new ArrayList<>();
    for (String id : readable) {
      Media media = byId.get(id);
      if (media != null) {
        result.add(media);
      }
    }
    return result;
  }
}
