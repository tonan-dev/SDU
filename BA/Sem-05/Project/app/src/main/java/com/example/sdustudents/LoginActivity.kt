package com.example.sdustudents

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sdustudents.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    lateinit var db: AppDatabase
    lateinit var sp: SharedPreferences

    lateinit var email: EditText
    lateinit var password: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        db = AppDatabase.getAppDatabase(this)!!
        sp = getSharedPreferences("login", MODE_PRIVATE)

        email = findViewById(R.id.emailLoginText)
        password = findViewById(R.id.passwordLoginText)
    }

    fun login(View: View){
        val email = email.text.toString()
        val password = password.text.toString()

        // async data call to DB
        CoroutineScope(Dispatchers.Main).launch {
            loginUser(email, password)
        }
    }

    // suspending / async function
    private suspend fun loginUser(email: String, password: String) {
        val user = db.userDao().loadByEmail(email)
        if (user != null && user.password == password){
            sp.edit().putBoolean("logged", true).apply()
            sp.edit().putString("id", user.userId).apply()
            Log.i("login logged +", sp.getBoolean("logged", false).toString())
            val intent = Intent(this, MainActivity::class.java).apply {}
            startActivity(intent)
        }
        else{
            val toast = Toast.makeText(
                this,
                "Wrong login info!",
                Toast.LENGTH_SHORT
            )
            toast.show()
        }
    }

    fun signUp(View: View){
        val intent = Intent(this, SignUpActivity::class.java).apply {}
        startActivity(intent)
    }
}