package com.example.sdustudents.db.tag

import androidx.room.*

@Dao
interface TagDao {
    @Query("SELECT * FROM TagList")
    suspend fun getAll(): List<Tag>

    @Query("SELECT * FROM TagList WHERE :tagID = tagId")
    suspend fun loadByID(tagID: String): Tag

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: Tag)

    @Delete
    suspend fun delete(tag: Tag)
}