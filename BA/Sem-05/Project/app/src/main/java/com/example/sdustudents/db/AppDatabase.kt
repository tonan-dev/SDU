package com.example.sdustudents.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase

import com.example.sdustudents.db.user.User
import com.example.sdustudents.db.post.Post
import com.example.sdustudents.db.tag.Tag
import com.example.sdustudents.db.comment.Comment
import com.example.sdustudents.db.vote.Vote
import com.example.sdustudents.db.faq.Faq

import com.example.sdustudents.db.user.UserDao
import com.example.sdustudents.db.post.PostDao
import com.example.sdustudents.db.tag.TagDao
import com.example.sdustudents.db.comment.CommentDao
import com.example.sdustudents.db.vote.VoteDao
import com.example.sdustudents.db.faq.FaqDao

import com.example.sdustudents.db.post.PostTagCrossRef

@Database(entities = [
    User::class,
    Post::class,
    Tag::class,
    Comment::class,
    Vote::class,
    Faq::class,
    PostTagCrossRef::class], version = 8)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun tagDao(): TagDao
    abstract fun commentDao(): CommentDao
    abstract fun voteDao(): VoteDao
    abstract fun faqDao(): FaqDao

    companion object {
        private var INSTANCE: AppDatabase? = null

        fun getAppDatabase(context: Context): AppDatabase? {
            if (INSTANCE == null) {
                INSTANCE = databaseBuilder(context.applicationContext, AppDatabase::class.java, "AppDatabase")
                    //Do not allow main thread queries in your final prototypes!
                    //.allowMainThreadQueries()
                    //Nukes the data when version is shifted / scheme updated
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return INSTANCE
        }
    }
}