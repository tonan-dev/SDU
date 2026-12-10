package com.example.sdustudents.db.post

import androidx.room.*

@Dao
interface PostDao {
    @Query("SELECT * FROM PostList")
    suspend fun getAll(): List<Post>

    @Transaction
    @Query("SELECT * FROM PostList")
    suspend fun getAllWithRelations(): List<PostRelations>

    @Transaction
    @Query("SELECT * FROM PostList WHERE :userId = userId")
    suspend fun getAllWithRelationsForUser(userId: String): List<PostRelations>

    @Query("SELECT * FROM PostList WHERE :postID = postId")
    suspend fun loadByID(postID: String): Post

    @Query("SELECT * FROM PostList WHERE :postID = postId")
    suspend fun loadWithRelationsByID(postID: String): PostRelations

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: Post)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostTagCrossRef(crossRef: PostTagCrossRef)

    @Delete
    suspend fun delete(post: Post)
}