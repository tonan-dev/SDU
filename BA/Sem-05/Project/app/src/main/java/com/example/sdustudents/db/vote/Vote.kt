package com.example.sdustudents.db.vote

import androidx.room.*

@Entity(tableName = "VoteList")
data class Vote(
    @PrimaryKey val voteId: String,
    @ColumnInfo(name = "userId") val userId: String,
    @ColumnInfo(name = "postId") val postId: String,
    @ColumnInfo(name = "type") val type: Boolean,
    @ColumnInfo(name = "created") val created: Long
)
