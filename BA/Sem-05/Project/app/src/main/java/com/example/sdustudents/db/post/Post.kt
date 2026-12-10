package com.example.sdustudents.db.post

import androidx.room.*

@Entity(tableName = "PostList")
data class Post(
    @PrimaryKey val postId: String,
    @ColumnInfo(name = "userId") val userId: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "created") val created: Long,
    @ColumnInfo(name = "location") val location: String,
    @ColumnInfo(name = "image") val image: String,
)