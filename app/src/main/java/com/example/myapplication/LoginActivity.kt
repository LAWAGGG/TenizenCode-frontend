package com.example.myapplication

import android.app.ProgressDialog
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailEditText = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        loginButton = findViewById(R.id.buttonLogin)
        registerTextView = findViewById(R.id.textViewRegister)

        registerTextView.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                LoginUser(email, password).execute()
            }
        }
    }

    inner class LoginUser(
        private val email: String,
        private val password: String
    ) : AsyncTask<Void, Void, String>() {

        private lateinit var progressDialog: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            progressDialog = ProgressDialog.show(
                this@LoginActivity,
                "Login",
                "Memeriksa akun...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val data = HashMap<String, String>()
            data["email"] = email
            data["password"] = password

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(
                "http://10.0.2.2:8000/login.php",
                data
            )
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            progressDialog.dismiss()

            try {
                Log.d("LOGIN_RESPONSE", result)  // Tambahkan untuk debug

                val jsonObject = JSONObject(result.trim())
                val status = jsonObject.getString("status")
                val message = jsonObject.getString("message")

                if (status.equals("success", ignoreCase = true)) {
                    val data = jsonObject.getJSONObject("data")
                    val otp = data.getString("otp")
                    val emailUser = data.getString("email")

                    val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                    intent.putExtra("email", emailUser)
                    intent.putExtra("otp", otp)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
                }


            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Terjadi kesalahan saat parsing JSON", Toast.LENGTH_LONG).show()
                Log.e("LOGIN_ERROR", "Error parsing response: ${e.message}")
            }
        }
    }
}