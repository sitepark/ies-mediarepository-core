package com.sitepark.ies.mediarepository.core.port;

/** Port via which the rights of the current user on an element holding a medium are queried. */
public interface HolderAccessControl {

  /** Whether the current user may read the holding element. */
  boolean isHolderReadable(String holderId);

  /** Whether the current user may change the holding element. */
  boolean isHolderWritable(String holderId);

  /** Whether the current user may remove the holding element. */
  boolean isHolderRemovable(String holderId);
}
