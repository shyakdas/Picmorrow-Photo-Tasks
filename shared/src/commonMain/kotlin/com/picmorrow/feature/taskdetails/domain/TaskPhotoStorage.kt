package com.picmorrow.feature.taskdetails.domain

interface TaskPhotoStorage {
    /**
     * Ensures the photo has one published gallery copy. Repeated calls for the same path are idempotent.
     *
     * @throws GalleryAccessDeniedException when the user has not allowed adding to the photo library.
     */
    suspend fun saveToGallery(photoPath: String)

    suspend fun deleteLocalPhoto(photoPath: String)
}

/** The platform refused to add photos to the user's gallery because permission was denied. */
class GalleryAccessDeniedException : IllegalStateException("Adding photos to the gallery is not allowed")
