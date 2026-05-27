package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DramaDao {
  @Query("SELECT * FROM dramas")
  fun getAllDramas(): Flow<List<DramaEntity>>

  @Query("SELECT * FROM dramas WHERE id = :id")
  suspend fun getDramaById(id: String): DramaEntity?

  @Query("SELECT * FROM dramas WHERE id = :id")
  fun getDramaByIdFlow(id: String): Flow<DramaEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDrama(drama: DramaEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDramas(dramas: List<DramaEntity>)

  @Query("UPDATE dramas SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun updateFavorite(id: String, isFavorite: Boolean)

  @Query("UPDATE dramas SET lastPlayedEpisode = :episode WHERE id = :id")
  suspend fun updateLastPlayedEpisode(id: String, episode: Int)
}
