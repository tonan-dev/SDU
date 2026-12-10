package com.example.sdustudents.db.faq

import androidx.room.*

@Entity(tableName = "FaqList")
data class Faq(
    @PrimaryKey val faqId: String,
    @ColumnInfo(name = "userId") val userId: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "created") val created: String,
    @ColumnInfo(name = "location") val location: String,
    @ColumnInfo(name = "image") val image: String,
)