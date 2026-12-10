package com.example.sdustudents.db.tag

import androidx.room.*

@Entity(tableName = "TagList")
data class Tag(
    @PrimaryKey val tagId: String,
    @ColumnInfo(name = "title") val title: String
){
    override fun toString(): String {
        return this.title
    }
}