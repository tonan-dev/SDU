package com.example.sdustudents.db.faq

import androidx.room.*

@Dao
interface FaqDao {
    @Query("SELECT * FROM FaqList")
    suspend fun getAll(): List<Faq>

    @Query("SELECT * FROM FaqList WHERE :faqID = faqID")
    suspend fun loadByID(faqID: String): Faq

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(faq: Faq)

    @Delete
    suspend fun delete(faq: Faq)
}