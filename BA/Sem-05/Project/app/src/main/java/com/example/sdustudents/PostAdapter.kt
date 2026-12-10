package com.example.sdustudents

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import android.widget.*
import androidx.core.content.ContextCompat.startActivity
import com.example.sdustudents.db.AppDatabase
import com.example.sdustudents.db.post.PostRelations
import com.example.sdustudents.db.vote.Vote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import kotlin.collections.ArrayList

const val PAYLOAD = "com.example.sdustudents.PAYLOAD"

class PostAdapter(private var data: ArrayList<PostRelations>) :
    RecyclerView.Adapter<PostAdapter.ViewHolder>(),
    Filterable {

    lateinit var db : AppDatabase

    var discardedData: ArrayList<PostRelations> = data.copyOf()

    inner class ViewHolder(item: View) : RecyclerView.ViewHolder(item) {
        //val postImage: ImageView = item.findViewById(R.id.listPostImageView)
        val postTitle: TextView = item.findViewById(R.id.listPostTitle)
        val postText: TextView = item.findViewById(R.id.listPostText)
        val postVotes: TextView = item.findViewById(R.id.listVotesTextView)
        val postComments: TextView = item.findViewById(R.id.listCommentTextView)
        // val postPins: TextView = item.findViewById(R.id.listPinTextView)

        // Buttons
        val upvoteButton: ImageButton = item.findViewById(R.id.listUpvoteButton)
        val downvoteButton: ImageButton = item.findViewById(R.id.listDownvoteButton)
        val commentButton: ImageButton = item.findViewById(R.id.listCommentButton)
        // val pinButton: ImageButton = item.findViewById(R.id.listPinButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.post_view_holder, parent, false)
        val holder = ViewHolder(view)

        db = AppDatabase.getAppDatabase(parent.context)!!

        // Click on comment or post -> Display post
        holder.itemView.setOnClickListener { displayPost(holder, parent) }
        holder.commentButton.setOnClickListener { displayPost(holder, parent) }

        // Vote
        holder.upvoteButton.setOnClickListener { vote(holder, data[holder.adapterPosition], true) }
        holder.downvoteButton.setOnClickListener {vote(holder,data[holder.adapterPosition],false) }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        //holder.postImage.setImageURI(data[position].image.toUri())
        holder.postTitle.text = data[position].post.title
        holder.postText.text = data[position].post.text
        displayVotes(holder, data[position])
        displayComments(holder, data[position])
        // displayPins(holder, data[position])
    }

    override fun getItemCount(): Int {
        return data.size
    }

    // Get data
    private fun displayVotes(holder: ViewHolder, post: PostRelations){
        holder.postVotes.text = post.getTotalVotes().toString()
    }
    private fun displayComments(holder: ViewHolder, post: PostRelations){
        holder.postComments.text = post.getTotalComments().toString()
    }
    /*
    private fun displayPins(holder: ViewHolder, post: PostRelations){

    }
     */

    // Actions
    private fun vote(holder: ViewHolder, post: PostRelations, type: Boolean){
        val vote = Vote(UUID.randomUUID().toString(), "1", post.post.postId, type, Calendar.getInstance().timeInMillis)

        // async data call to DB
        CoroutineScope(Dispatchers.Main).launch {
            upvotePost(holder, post, vote)
        }
    }

    private suspend fun upvotePost(holder: ViewHolder, post: PostRelations, vote: Vote) {
        db.voteDao().insert(vote)
        val newVotes = ArrayList(post.votes)
        newVotes.add(vote)
        post.votes = newVotes
        displayVotes(holder, post)
    }

    /*
    private fun pin(){
        // TODO: Implement pins
    }
    */

    private fun displayPost(holder: ViewHolder, parent: ViewGroup){
        val post = data[holder.adapterPosition]
        val intent = Intent(parent.context, ShowPostActivity::class.java).apply {
            putExtra(PAYLOAD, post.post.postId)
        }
        startActivity(parent.context, intent, null)
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(query: CharSequence?): FilterResults {
                val queryString = query?.toString()?.lowercase()

                val filterResults = FilterResults()
                filterResults.values = if (queryString == null || queryString.isEmpty()) {
                    discardedData
                } else {
                    data.filter {
                        it.post.title.lowercase().contains(queryString) ||
                        it.post.text.lowercase().contains(queryString)
                    }
                }

                return filterResults
            }

            override fun publishResults(query: CharSequence?, filterResults: FilterResults) {
                val resultsArrayList: ArrayList<PostRelations> = filterResults.values as ArrayList<PostRelations>

                data = resultsArrayList
                notifyDataSetChanged()
            }
        }
    }
}

private fun <E> ArrayList<E>.copyOf(): ArrayList<E> {
    val original = this
    return ArrayList<E>().apply { addAll(original) }
}
