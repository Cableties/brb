package com.brb.app.call

import android.net.Uri

/**
 * Visual treatment of the incoming call screen.
 * Deliberately generic — do not clone Teams/WhatsApp branding.
 */
enum class CallStyle {
    /** Classic phone call: full-bleed dark screen, name + sub-label, swipe-free accept/decline. */
    MOBILE,

    /** Generic "work video call": lighter chrome, video-call iconography, org sub-label. */
    WORK_VIDEO
}

data class CallProfile(
    val id: String,
    val displayName: String,
    /** Small line under the name: "mobile", "Work call", "iPhone". Sells the illusion. */
    val subLabel: String,
    val style: CallStyle = CallStyle.MOBILE,
    val avatarUri: Uri? = null,
    /** null = use the device's own default ringtone (most convincing, and no licensing issue). */
    val ringtoneUri: Uri? = null,
    /** Raw resource for the muffled voice loop played when answered. null = silent call. */
    val answerAudioRes: Int? = null
) {
    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

/** Hard-coded for step 1. Replaced by Room in step 2. */
object DemoProfiles {
    val mum = CallProfile(
        id = "mum",
        displayName = "Mum",
        subLabel = "mobile"
    )

    val boss = CallProfile(
        id = "boss",
        displayName = "Sarah Whitfield",
        subLabel = "Work call",
        style = CallStyle.WORK_VIDEO
    )

    val dad = CallProfile(
        id = "dad",
        displayName = "Dad",
        subLabel = "mobile"
    )

    val all = listOf(mum, dad, boss)

    fun byId(id: String?): CallProfile = all.firstOrNull { it.id == id } ?: mum
}
