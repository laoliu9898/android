package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dramas")
data class DramaEntity(
  @PrimaryKey val id: String,
  val title: String,
  val year: String,
  val region: String,
  val episodesCount: Int,
  val description: String,
  val imageUrl: String,
  val isFavorite: Boolean = false,
  val lastPlayedEpisode: Int = 1
)
