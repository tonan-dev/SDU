package com.example.sdustudents.ui.post

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import com.example.sdustudents.db.post.Post
import com.example.sdustudents.R
import com.example.sdustudents.databinding.FragmentPostBinding
import java.util.*
import com.example.sdustudents.db.AppDatabase
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.example.sdustudents.db.post.PostTagCrossRef
import com.example.sdustudents.db.tag.Tag
import com.example.sdustudents.db.user.User
import com.example.sdustudents.ui.profile.ProfileFragment
import com.hootsuite.nachos.NachoTextView
import com.hootsuite.nachos.chip.Chip
import com.hootsuite.nachos.terminator.ChipTerminatorHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.collections.ArrayList

class PostFragment : Fragment() {

    lateinit var db: AppDatabase
    lateinit var tags: ArrayList<Tag>
    lateinit var adapter: ArrayAdapter<Tag>
    lateinit var sp: SharedPreferences
    private var _binding: FragmentPostBinding? = null

    private var user: User? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPostBinding.inflate(inflater, container, false)
        val root: View = binding.root
        db = AppDatabase.getAppDatabase(requireContext())!!
        sp = requireActivity().getSharedPreferences("login", Context.MODE_PRIVATE)

        tags = ArrayList()
        adapter = ArrayAdapter<Tag>(root.context, android.R.layout.simple_dropdown_item_1line, tags)

        val tagView = root.findViewById<NachoTextView>(R.id.tagText)
        tagView.setAdapter(adapter)
        tagView.addChipTerminator('\n', ChipTerminatorHandler.BEHAVIOR_CHIPIFY_ALL)

        // async data call to DB
        CoroutineScope(Dispatchers.Main).launch {
            fetchUser(root)
            fetchTags()
        }

        var saveBtn: Button = root.findViewById(R.id.savePostBtn)
        saveBtn.setOnClickListener(View.OnClickListener {
            val editTitleText = root.findViewById<EditText>(R.id.titleText)
            val title = editTitleText.text.toString()

            val editTextText = root.findViewById<EditText>(R.id.textText)
            val text = editTextText.text.toString()

            val userId: String = user?.userId.toString()
            val post = Post(UUID.randomUUID().toString(), userId, title, text, Calendar.getInstance().timeInMillis, "", "")

            // async data call to DB
            CoroutineScope(Dispatchers.Main).launch {
                var postTags = saveNewTags(tagView.allChips)
                savePost(post, postTags)
            }

            editTitleText.text.clear()
            editTextText.text.clear()

            Navigation.findNavController(root).navigate(R.id.navigation_feed)
        })

        return root
    }

    // suspending / async function
    private suspend fun fetchUser(root: View) {
        if (sp.getBoolean("logged", false)) {           // is logged in
            val id: String? = sp.getString("id", "null")
            if (id != null) {                                       // has an id set
                user = db.userDao().loadByID(id)
            }
        }

        // check if logged in
        if (user == null) {                                         // no user found
            // login first!
            val toast = Toast.makeText(
                root.context,
                "Login before posting!",
                Toast.LENGTH_SHORT
            )
            toast.show()

            // change fragment
            val fragmentManager = parentFragmentManager
            fragmentManager.commit {
                setReorderingAllowed(true)
                replace<ProfileFragment>(R.id.nav_host_fragment_activity_menu)
            }
        }
    }

    // suspending / async function
    private suspend fun fetchTags() {
        var ts: List<Tag> = db.tagDao().getAll()
        tags.addAll(ts)
        adapter.notifyDataSetChanged()
    }

    private suspend fun saveNewTags(allChips: MutableList<Chip>): ArrayList<Tag> {
        val postTags = ArrayList<Tag>()
        // Iterate over all of the chips in the NachoTextView
        for (chip in allChips) {
            val text = chip.text.toString().lowercase()
            val data = chip.data

            if (data != null) {
                val tag: Tag = data as Tag
                postTags.add(tag)
            }
            else { // new tag value
                val tag = Tag(UUID.randomUUID().toString(), text)
                db.tagDao().insert(tag)
                postTags.add(tag)
            }
        }
        return postTags
    }

    // suspending / async function
    private suspend fun savePost(post: Post, postTags: ArrayList<Tag>) {
        println("Saving post!")
        db.postDao().insert(post)
        for (tag in postTags) {
            db.postDao().insertPostTagCrossRef(PostTagCrossRef(post.postId, tag.tagId))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}