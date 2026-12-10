package com.example.sdustudents

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_profile)
    }

    fun login(View: View){
        val intent = Intent(this, LoginActivity::class.java).apply {}
        startActivity(intent)
    }
}