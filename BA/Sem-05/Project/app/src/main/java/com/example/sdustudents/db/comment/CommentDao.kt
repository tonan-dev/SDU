package com.example.sdustudents.db.comment

import androidx.room.*

@Dao
interface CommentDao {
    @Query("SELECT * FROM CommentList")
    suspend fun getAll(): List<Comment>

    @Query("SELECT * FROM CommentList WHERE :commentID = commentID")
    suspend fun loadByID(commentID: String): Comment

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: Comment)

    @Delete
    suspend fun delete(comment: Comment)
}