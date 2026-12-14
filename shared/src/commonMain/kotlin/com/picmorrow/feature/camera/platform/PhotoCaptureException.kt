package com.picmorrow.feature.camera.platform

/** A photo could not be taken or saved; reported to Crashlytics as a non-fatal. */
class PhotoCaptureException(message: String, cause: Throwable? = null) : Exception(message, cause)
