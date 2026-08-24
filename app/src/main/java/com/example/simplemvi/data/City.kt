package com.example.simplemvi.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class City(
    val name: String,
    val city: String,
) : Parcelable


data class User(
    val id: String,
    val name: String,
)