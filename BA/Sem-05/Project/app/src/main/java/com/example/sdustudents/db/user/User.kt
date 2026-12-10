package com.example.sdustudents.db.user

import androidx.room.*

@Entity(tableName = "UserList")
data class User(
    @PrimaryKey val userId: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "email") val email: String,
    @ColumnInfo(name = "password") val password: String,
    @ColumnInfo(name = "school") val school: String,
    @ColumnInfo(name = "major") val major: String
)