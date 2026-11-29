package app.klangyu.core.model

/**
 * Domain track. Maps to Room later (SPEC section 6).
 * MediaStore id is the stable primary key.
 */
data class Track(
    val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val albumArtUri: String? = null,
    val trackNo: Int? = null,
    val discNo: Int? = null,
    val year: Int? = null,
    val genre: String? = null,
    val path: String? = null,
    val isFavourite: Boolean = false,
    val playCount: Int = 0,
)
