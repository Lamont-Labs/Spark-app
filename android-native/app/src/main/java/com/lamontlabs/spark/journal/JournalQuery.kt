package com.lamontlabs.spark.journal

import com.lamontlabs.spark.data.ReflectionEntity

internal fun matchReflections(
    entries: List<ReflectionEntity>,
    search: String,
    kind: String
): List<ReflectionEntity> {
    val term = search.trim()
    return entries.filter { entry ->
        (kind == "ALL" || entry.kind == kind) &&
            (term.isEmpty() || entry.body.contains(term, ignoreCase = true))
    }
}
