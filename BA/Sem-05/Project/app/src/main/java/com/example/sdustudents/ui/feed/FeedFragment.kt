package com.example.sdustudents.ui.feed

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.sdustudents.db.AppDatabase
import com.example.sdustudents.db.post.Post
import com.example.sdustudents.PostAdapter
import com.example.sdustudents.R
import com.example.sdustudents.databinding.FragmentFeedBinding
import com.example.sdustudents.db.comment.Comment
import com.example.sdustudents.db.post.PostRelations
import com.example.sdustudents.db.post.PostTagCrossRef
import com.example.sdustudents.db.tag.Tag
import com.example.sdustudents.db.vote.Vote
import java.util.*
import kotlin.collections.ArrayList
import com.example.sdustudents.db.post.PostRelations.*
import com.example.sdustudents.db.user.User
import kotlinx.coroutines.*

class FeedFragment : Fragment() {

    lateinit var db: AppDatabase
    lateinit var feed: ArrayList<PostRelations>
    lateinit var adapter: PostAdapter
    private var _binding: FragmentFeedBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        val root: View = binding.root

        // UI Elements
        val hotButton: ImageButton = root.findViewById(R.id.hotButton)
        val newButton: ImageButton = root.findViewById(R.id.newButton)
        val topButton: ImageButton = root.findViewById(R.id.topButton)
        val risingButton: ImageButton = root.findViewById(R.id.risingButton)
        val pinnedButton: ImageButton = root.findViewById(R.id.pinnedButton)
        val searchView: SearchView = root.findViewById(R.id.searchView)

        // Setup the search view
        searchView.queryHint = "Search"
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText)
                return false
            }

        })

        // Populate post list
        db = AppDatabase.getAppDatabase(requireContext())!!

        // Populate RecyclerView
        var recyclerView: RecyclerView = root.findViewById(R.id.postListView)
        recyclerView.setHasFixedSize(true)
        var layoutManager = StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
        //var layoutManager = LinearLayoutManager(this)
        recyclerView.layoutManager = layoutManager

        feed = ArrayList()
        adapter = PostAdapter(feed)
        recyclerView.adapter = adapter

        // Event Listeners
        binding.hotButton.setOnClickListener(View.OnClickListener { sortFeedTop() })
        binding.newButton.setOnClickListener(View.OnClickListener { sortFeedNew() })

        // async data call to DB
        CoroutineScope(Dispatchers.Main).launch {
            seedDatabase()
            fetchFeed()
        }

        return root
    }

    // suspending / async function
    private suspend fun fetchFeed() {
        var posts: List<PostRelations> = db.postDao().getAllWithRelations()
        feed.addAll(posts)
        adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Sort posts
    fun sortFeedTop(){
        Collections.sort(feed, VotesTopComparator())
        adapter.notifyDataSetChanged()
    }
    fun sortFeedNew(){
        Collections.sort(feed, DateComparator())
        adapter.notifyDataSetChanged()
    }
    fun sortHot(){
        // Sort by hot
    }
    fun showPinned(){
        // Show pinned
    }

    fun search() {

    }
    
    private suspend fun seedDatabase(){
        //Populates database if empty
        if(db.userDao().getAll().isEmpty()){
            var user = User(UUID.randomUUID().toString(),"John Doe","test","test","SDU Odense","Software Engineering")
            db.userDao().insert(user)
        }
        if(db.postDao().getAll().isEmpty()){
            Log.i("DatabaseTest", "Ran Database Population")
            var post1 = Post("1", "1", "Cantina closed", "I hate this.", 1234561, "", "")
            var post2 = Post("2", "2", "Lockers", "I heard that you can get access to a locker for free, how do i do that?", 1234562, "", "")
            var post3 = Post("3", "3", "FREE COFFEE!!!", "REEEEEEEEEEEEEEEEEEEEEEEE.", 1234563, "", "")
            var post4 = Post("4", "4", "Parking lots?", "Why isn't SDU adding more parking lots in front of TEK?", 1234564, "", "")
            var post5 = Post("5", "5", "I love this app!", "This i great!", 1234565, "", "")

            db.postDao().insert(post5)
            db.postDao().insert(post1)
            db.postDao().insert(post2)
            db.postDao().insert(post4)
            db.postDao().insert(post3)

        }
        if(db.commentDao().getAll().isEmpty()){
            var comment1 = Comment("1", "1", "1", "1", Calendar.getInstance().timeInMillis)
            var comment2 = Comment("2", "1", "1", "2", Calendar.getInstance().timeInMillis)
            db.commentDao().insert(comment1)
            db.commentDao().insert(comment2)

            var comment3 = Comment("1", "1", "2", "1", Calendar.getInstance().timeInMillis)
            var comment4 = Comment("2", "1", "2", "2", Calendar.getInstance().timeInMillis)
            var comment5 = Comment("1", "1", "2", "1", Calendar.getInstance().timeInMillis)
            var comment6 = Comment("2", "1", "2", "2", Calendar.getInstance().timeInMillis)
            db.commentDao().insert(comment3)
            db.commentDao().insert(comment4)
            db.commentDao().insert(comment5)
            db.commentDao().insert(comment6)

            var comment7 = Comment("2", "1", "3", "2", Calendar.getInstance().timeInMillis)
            db.commentDao().insert(comment7)

            var comment8 = Comment("2", "1", "4", "2", Calendar.getInstance().timeInMillis)
            db.commentDao().insert(comment8)
        }
        if(db.voteDao().getAll().isEmpty()){
            var vote1 = Vote(UUID.randomUUID().toString(), "1", "1", false, Calendar.getInstance().timeInMillis)
            var vote2 = Vote(UUID.randomUUID().toString(), "1", "1", false, Calendar.getInstance().timeInMillis)
            db.voteDao().insert(vote1)
            db.voteDao().insert(vote2)

            var vote3 = Vote(UUID.randomUUID().toString(), "1", "2", true, Calendar.getInstance().timeInMillis)
            db.voteDao().insert(vote3)

            var vote4 = Vote(UUID.randomUUID().toString(), "1", "3", true, Calendar.getInstance().timeInMillis)
            var vote5 = Vote(UUID.randomUUID().toString(), "1", "3", true, Calendar.getInstance().timeInMillis)
            db.voteDao().insert(vote4)
            db.voteDao().insert(vote5)

            var vote6 = Vote(UUID.randomUUID().toString(), "1", "4", true, Calendar.getInstance().timeInMillis)
            var vote7 = Vote(UUID.randomUUID().toString(), "1", "4", true, Calendar.getInstance().timeInMillis)
            db.voteDao().insert(vote6)
            db.voteDao().insert(vote7)

            var vote8 = Vote(UUID.randomUUID().toString(), "1", "5", true, Calendar.getInstance().timeInMillis)
            var vote9 = Vote(UUID.randomUUID().toString(), "1", "5", true, Calendar.getInstance().timeInMillis)
            var vote10 = Vote(UUID.randomUUID().toString(), "1", "5", true, Calendar.getInstance().timeInMillis)
            db.voteDao().insert(vote8)
            db.voteDao().insert(vote9)
            db.voteDao().insert(vote10)
        }
        if(db.tagDao().getAll().isEmpty()){
            var tag1 = Tag("1", "Software")
            var tag2 = Tag("2", "Engineering")
            db.tagDao().insert(tag1)
            db.tagDao().insert(tag2)

            db.postDao().insertPostTagCrossRef(PostTagCrossRef("1","1"))
            db.postDao().insertPostTagCrossRef(PostTagCrossRef("1","2"))
            db.postDao().insertPostTagCrossRef(PostTagCrossRef("2","2"))
        }
    }
}