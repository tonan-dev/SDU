package com.example.sdustudents.db.vote

import androidx.room.*

@Dao
interface VoteDao {
    @Query("SELECT * FROM VoteList")
    suspend fun getAll(): List<Vote>

    @Query("SELECT * FROM VoteList WHERE :voteID = voteId")
    suspend fun loadByID(voteID: String): Vote

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vote: Vote)

    @Delete
    suspend fun delete(vote: Vote)
}