package com.marcofidalgo.notes.domain.location

interface LocationTracker {
    suspend fun getCurrentLocation(): Pair<Double, Double>?
}
