package com.sitepark.ies.mediarepository.core.domain.service;

import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.HolderAccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaHolderRepository;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * The rights on the media: a medium has the rights of the elements holding it. The current user may
 * read, edit or remove a medium if the user may read, change or remove one of its holders. A medium
 * without a holder may be read and removed, but not edited.
 *
 * <p>The holders are kept for the lifetime of the instance, so one instance should serve one
 * request only.
 */
public final class HolderBasedAccessControl implements AccessControl {

  private final MediaHolderRepository holders;
  private final HolderAccessControl holderAccess;
  private final Map<String, List<String>> holdersOfMedia = new ConcurrentHashMap<>();

  @Inject
  public HolderBasedAccessControl(MediaHolderRepository holders, HolderAccessControl holderAccess) {
    this.holders = holders;
    this.holderAccess = holderAccess;
  }

  @Override
  public boolean isMediaRemovable(String id) {
    return this.anyHolder(id, this.holderAccess::isHolderRemovable, true);
  }

  @Override
  public boolean isMediaReadable(String id) {
    return this.anyHolder(id, this.holderAccess::isHolderReadable, true);
  }

  @Override
  public boolean isMediaEditable(String id) {
    return this.anyHolder(id, this.holderAccess::isHolderWritable, false);
  }

  private boolean anyHolder(String id, Predicate<String> allowed, boolean withoutHolder) {
    List<String> holdersOfMedium =
        this.holdersOfMedia.computeIfAbsent(id, this.holders::getHolders);
    if (holdersOfMedium.isEmpty()) {
      return withoutHolder;
    }
    return holdersOfMedium.stream().anyMatch(allowed);
  }
}
