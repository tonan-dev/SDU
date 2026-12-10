package com.example.sdustudents.db.post

import androidx.room.Entity

@Entity(primaryKeys = ["postId", "tagId"])
data class PostTagCrossRef (
    val postId: String,
    val tagId: String
)