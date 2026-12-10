package com.example.sdustudents.ui.setting

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import com.example.sdustudents.LoginActivity
import com.example.sdustudents.R
import com.example.sdustudents.databinding.FragmentSettingBinding

class SettingFragment : Fragment() {
    private var _binding: FragmentSettingBinding? = null
    lateinit var sp: SharedPreferences

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)
        val root: View = binding.root

        sp = requireActivity().getSharedPreferences("login", Context.MODE_PRIVATE)

        var logoutBtn: Button = root.findViewById(R.id.button_logout)

        if (sp.getBoolean("logged", false)) {
            logoutBtn.visibility = View.VISIBLE
        }
        else {
            logoutBtn.visibility = View.GONE
        }

        logoutBtn.setOnClickListener(View.OnClickListener {
            sp.edit().putBoolean("logged", false).apply()
            sp.edit().putString("id", null).apply()
            Navigation.findNavController(root).navigate(R.id.navigation_feed)
        })

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}