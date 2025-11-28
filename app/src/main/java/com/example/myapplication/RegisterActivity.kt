package com.example.myapplication
import android.app.ProgressDialog
import android.os.AsyncTask
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etUsername = findViewById(R.id.etUsername)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnRegister = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua data harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                RegisterUser(username, email, password).execute()
            }
        }
    }

    inner class RegisterUser(
        private val username: String,
        private val email: String,
        private val password: String
    ) : AsyncTask<Void, Void, String>() {

        private lateinit var progressDialog: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            progressDialog = ProgressDialog.show(
                this@RegisterActivity,
                "Register",
                "Mendaftarkan akun...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val data = HashMap<String, String>()
            data["username"] = username
            data["email"] = email
            data["password"] = password

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(
                "http://192.168.100.147:8000/register.php",
                data
            )
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            progressDialog.dismiss()
            Toast.makeText(this@RegisterActivity, result, Toast.LENGTH_LONG).show()
            finish()
            // Optional: finish() kalau mau balik ke login
        }
    }
}