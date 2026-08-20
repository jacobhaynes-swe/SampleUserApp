package com.example.sampleuserapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RemoteKeyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(remoteKey: RemoteKey)

    @Query("SELECT * FROM RemoteKey WHERE label = :label")
    suspend fun getRemoteKey(label: String): RemoteKey?

    @Query("DELETE FROM RemoteKey WHERE label = :label")
    suspend fun deleteRemoteKey(label: String)
}
