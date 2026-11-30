package com.sitepark.ies.mediarepository.core.port;

/** Port via which the required rights can be queried. */
public interface AccessControl {

  boolean isMediaRemovable(String id);

  /** Whether the current user may read the medium. */
  boolean isMediaReadable(String id);

  /** Whether the current user may change the description of the medium. */
  boolean isMediaEditable(String id);
}
