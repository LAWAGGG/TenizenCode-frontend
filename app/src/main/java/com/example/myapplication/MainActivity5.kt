package com.example.myapplication

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity5 : AppCompatActivity() {
    private lateinit var editNama: EditText
    private lateinit var spinnerJK: Spinner
    private lateinit var editAlamat: EditText
    private lateinit var editTanggalLahir: EditText
    private lateinit var buttonSimpan: Button
    private lateinit var nis: String  // NIS ga diedit
    private val jkOptions = arrayOf("Laki-laki", "Perempuan")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.edit_student)

        editNama = findViewById(R.id.editNama)
        spinnerJK = findViewById(R.id.spinnerJK)
        editAlamat = findViewById(R.id.editAlamat)
        editTanggalLahir = findViewById(R.id.editTanggalLahir)
        buttonSimpan = findViewById(R.id.buttonSimpan)

        // Isi Spinner JK
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jkOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerJK.adapter = adapter

        // Ambil data dari Intent
        nis = intent.getStringExtra("nis").toString()
        editNama.setText(intent.getStringExtra("nama_siswa"))
        val jk = intent.getStringExtra("gender").toString()
        editAlamat.setText(intent.getStringExtra("alamat"))
        editTanggalLahir.setText(intent.getStringExtra("tanggal_lahir"))

        // Set pilihan Spinner sesuai data
        val jkIndex = jkOptions.indexOfFirst { it.equals(jk, ignoreCase = true) }
        if (jkIndex >= 0) {
            spinnerJK.setSelection(jkIndex)
        }

        // Klik Tanggal Lahir
        editTanggalLahir.setOnClickListener {
            showDatePicker()
        }

        buttonSimpan.setOnClickListener {
            updateData()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(this,
            { _, year, month, dayOfMonth ->
                val tanggal = String.format("%02d-%02d-%d", dayOfMonth, month + 1, year)
                editTanggalLahir.setText(tanggal)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.show()
    }

    private fun updateData() {
        val nama = editNama.text.toString().trim()
        val jk = spinnerJK.selectedItem.toString()
        val alamat = editAlamat.text.toString().trim()
        val tgllahir = editTanggalLahir.text.toString().trim()

        if (nama.isEmpty() || alamat.isEmpty() || tgllahir.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
            return
        }

        UpdateDataSiswa(nis, nama, jk, alamat, tgllahir).execute()
    }

    inner class UpdateDataSiswa(
        private val nis: String,
        private val nama: String,
        private val jk: String,
        private val alamat: String,
        private val tgllahir: String
    ) : android.os.AsyncTask<Void, Void, String>() {
        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(
                this@MainActivity5,
                "Memperbarui Data...",
                "Tunggu Sebentar...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val param = HashMap<String, String>()
            param["nis"] = nis
            param["nama_siswa"] = nama
            param["gender"] = jk
            param["alamat"] = alamat
            param["tanggal_lahir"] = tgllahir

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(Konfigurasi.URL_UPDATE_EMP, param)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            loading.dismiss()
            Toast.makeText(this@MainActivity5, result, Toast.LENGTH_SHORT).show()
            finish() // Kembali ke TampilSiswa
        }
    }
}