package com.example.sdustudents.db.comment

import androidx.room.*

@Entity(tableName = "CommentList")
data class Comment(
    @PrimaryKey val commentId: String,
    @ColumnInfo(name = "userId") val userId: String,
    @ColumnInfo(name = "postId") val postId: String,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "created") val created: Long
    )