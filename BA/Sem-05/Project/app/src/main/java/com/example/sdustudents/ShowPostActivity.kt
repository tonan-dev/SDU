package com.example.sdustudents

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.example.sdustudents.db.AppDatabase
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ShowPostActivity : AppCompatActivity() {

    lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_post)
        db = AppDatabase.getAppDatabase(this)!!

        // Get the Intent that started this activity and extract the string
        val postId = intent.getStringExtra(PAYLOAD)
        if (postId != null) {
            // async data call to DB
            CoroutineScope(Dispatchers.Main).launch {
                fetchPost(postId)
            }
        }
    }

    // suspending / async function
    private suspend fun fetchPost(postId: String) {
        val post = db.postDao().loadWithRelationsByID(postId)

        findViewById<TextView>(R.id.postTitle).apply {
            text = post.post.title
        }

        findViewById<TextView>(R.id.postText).apply {
            text = post.post.text
        }

        findViewById<TextView>(R.id.postLikes).apply {
            text = post.getTotalVotes().toString()
        }

        findViewById<TextView>(R.id.postComments).apply {
            text = post.getTotalComments().toString()
        }

        val imageUri = "https://www.gstatic.com/webp/gallery/4.sm.jpg"
        val imageView = findViewById<ImageView>(R.id.postImage)
        Picasso.get()
            .load(imageUri)
            .into(imageView)
    }
}