package com.lamontlabs.spark.data

import kotlinx.coroutines.sync.Mutex

/** Keeps journal photo removal and archive reads/restores from interleaving in this process. */
internal val journalPhotoAccess = Mutex()
