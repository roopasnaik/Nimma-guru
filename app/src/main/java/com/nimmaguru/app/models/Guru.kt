package com.nimmaguru.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Mentor profile shown in Search Guru and Guru Details.
 */
@Parcelize
data class Guru(
    val id: String,
    val name: String,
    /** Remote image URL (Glide). */
    val imageUrl: String,
    val skills: List<String>,
    val village: String,
    val availability: String,
    val experienceYears: Int,
    val languages: List<String>,
    val bio: String,
    val rating: Float
) : Parcelable {

    fun skillsDisplay(): String = skills.joinToString(", ")

    fun languagesDisplay(): String = languages.joinToString(", ")
}
