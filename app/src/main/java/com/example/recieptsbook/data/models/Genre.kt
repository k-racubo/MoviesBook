package com.example.recieptsbook.data.models

enum class Genre {
    ACTION, COMEDY, DRAMA, HORROR, SCI_FI, THRILLER, ANIMATION, OTHER;

    companion object {
        fun fromString(value: String): Genre = entries.find { it.name == value } ?: OTHER
    }
}