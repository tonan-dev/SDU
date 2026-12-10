package com.example.sdustudents.ui.profile

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.sdustudents.LoginActivity
import com.example.sdustudents.PostAdapter
import com.example.sdustudents.R
import com.example.sdustudents.databinding.FragmentProfileBinding
import com.example.sdustudents.db.AppDatabase
import com.example.sdustudents.db.post.PostRelations
import com.example.sdustudents.db.user.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    lateinit var db: AppDatabase
    private var _binding: FragmentProfileBinding? = null

    lateinit var myList: ArrayList<PostRelations>
    lateinit var myAdapter: PostAdapter
    lateinit var likedAdapter: PostAdapter
    lateinit var sp: SharedPreferences

    private var user: User? = null

    lateinit var username: TextView

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    lateinit var root: View
    lateinit var createPost: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        root = binding.root
        db = AppDatabase.getAppDatabase(requireContext())!!
        sp = requireActivity().getSharedPreferences("login", MODE_PRIVATE)
        createPost = root.findViewById(R.id.createPostIcon)

        createPost.setOnClickListener{
            Navigation.findNavController(root).navigate(R.id.navigation_post)
        }

        if (!sp.contains("logged")) {
            sp.edit().putBoolean("logged", false).apply()
        }

        Log.i("Profile logged", sp.getBoolean("logged", false).toString())

        var myRecyclerView: RecyclerView = root.findViewById(R.id.myPostsView)
        var likedRecyclerView: RecyclerView = root.findViewById(R.id.likedPostsView)
        myRecyclerView.setHasFixedSize(true)
        likedRecyclerView.setHasFixedSize(true)

        var myLayoutManager = StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
        var likedLayoutManager = StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
        myRecyclerView.layoutManager = myLayoutManager
        likedRecyclerView.layoutManager = likedLayoutManager

        myList = ArrayList()
        myAdapter = PostAdapter(myList)
        likedAdapter = PostAdapter(myList)
        myRecyclerView.adapter = myAdapter
        likedRecyclerView.adapter = likedAdapter

        // async data call to DB
        CoroutineScope(Dispatchers.Main).launch {
            fetchUser()
            if (user != null) {
                root.findViewById<TextView>(R.id.educationLine).apply {
                    text = user?.major
                }
                root.findViewById<TextView>(R.id.educationCity).apply {
                    text = user?.school
                }
                root.findViewById<TextView>(R.id.aboutMe).apply {
                    text = user?.name
                }
                root.findViewById<TextView>(R.id.username).apply {
                    text = user?.email
                }
            }
            else {
                // is not logged in
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {}
                startActivity(intent)
            }
            fetchPosts()
        }

        return root
    }

    // suspending / async function
    private suspend fun fetchUser() {
        if (sp.getBoolean("logged", false)) {           // is logged in
            val id: String? = sp.getString("id", "null")
            if (id != null) {                                       // has an id set
                user = db.userDao().loadByID(id)
            }
        }
    }

    // suspending / async function
    private suspend fun fetchPosts() {
        if (user != null) {
            var posts: List<PostRelations> = db.postDao().getAllWithRelationsForUser(user?.userId!!)
            myList.addAll(posts)
            myAdapter.notifyDataSetChanged()
            likedAdapter.notifyDataSetChanged()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}