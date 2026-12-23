package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CasaTilesDao {
    // Tiles
    @Query("SELECT * FROM tiles ORDER BY id ASC")
    fun observeTiles(): Flow<List<TileItem>>

    @Query("SELECT COUNT(*) FROM tiles")
    suspend fun countTiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTile(item: TileItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTiles(items: List<TileItem>)

    @Update
    suspend fun updateTile(item: TileItem)

    @Delete
    suspend fun deleteTile(item: TileItem)

    // Sanitary Ware
    @Query("SELECT * FROM sanitary_items ORDER BY id ASC")
    fun observeSanitaryItems(): Flow<List<SanitaryItem>>

    @Query("SELECT COUNT(*) FROM sanitary_items")
    suspend fun countSanitaryItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSanitaryItem(item: SanitaryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSanitaryItems(items: List<SanitaryItem>)

    @Update
    suspend fun updateSanitaryItem(item: SanitaryItem)

    @Delete
    suspend fun deleteSanitaryItem(item: SanitaryItem)

    // Doors
    @Query("SELECT * FROM doors ORDER BY id ASC")
    fun observeDoors(): Flow<List<DoorItem>>

    @Query("SELECT COUNT(*) FROM doors")
    suspend fun countDoors(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoor(item: DoorItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoors(items: List<DoorItem>)

    @Update
    suspend fun updateDoor(item: DoorItem)

    @Delete
    suspend fun deleteDoor(item: DoorItem)

    // Saved Quotes
    @Query("SELECT * FROM saved_quotes ORDER BY createdAtMillis DESC")
    fun observeSavedQuotes(): Flow<List<SavedQuote>>

    @Query("SELECT COUNT(*) FROM saved_quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: SavedQuote): Long

    @Delete
    suspend fun deleteQuote(quote: SavedQuote)
}
