package de.thm.mni.tuthor

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform