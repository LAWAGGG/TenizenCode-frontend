package com.example.myapplication

import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.AsyncTask
import android.os.Bundle
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream

class MainActivity2 : AppCompatActivity() {
    private lateinit var editTextNis: EditText
    private lateinit var editTextName: EditText
    private lateinit var spinnerJK: Spinner
    private lateinit var editTextAlamat: EditText
    private lateinit var editTextTglLahir: EditText
    private lateinit var imageViewQRCode: ImageView
    private lateinit var buttonGenerateQR: Button
    private lateinit var buttonAdd: Button
    private lateinit var buttonView: Button

    private var qrBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_students)

        editTextNis = findViewById(R.id.etNis)
        editTextName = findViewById(R.id.etNama)
        spinnerJK = findViewById(R.id.spJK)
        editTextAlamat = findViewById(R.id.etAlamat)
        editTextTglLahir = findViewById(R.id.etTglLahir)
        imageViewQRCode = findViewById(R.id.imageViewQRCode)
        buttonGenerateQR = findViewById(R.id.buttonGenerateQR)
        buttonAdd = findViewById(R.id.btnSimpan)
        buttonView = findViewById(R.id.btnTampil)

        // Inisialisasi Spinner
        val jkOptions = arrayOf("Laki-laki", "Perempuan")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jkOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerJK.adapter = adapter

        // Tombol Generate QR Code
        buttonGenerateQR.setOnClickListener {
            val nis = editTextNis.text.toString().trim()

            if (nis.isNotEmpty()) {
                qrBitmap = generateQRCode(nis)
                imageViewQRCode.setImageBitmap(qrBitmap)
                Toast.makeText(this, "QR Code Berhasil Dibuat", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "NIS tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol Tambah Siswa
        buttonAdd.setOnClickListener {
            val nis = editTextNis.text.toString().trim()
            val name = editTextName.text.toString().trim()
            val kelamin = spinnerJK.selectedItem.toString()
            val alamat = editTextAlamat.text.toString().trim()
            val tglLahir = editTextTglLahir.text.toString().trim()

            if (nis.isNotEmpty() && name.isNotEmpty() && kelamin.isNotEmpty() &&
                alamat.isNotEmpty() && tglLahir.isNotEmpty() && qrBitmap != null) {
                val qrImageBase64 = bitmapToBase64(qrBitmap!!)
                AddEmployee(nis, name, kelamin, alamat, tglLahir, qrImageBase64).execute()
            } else {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol Lihat Data
        buttonView.setOnClickListener {
            startActivity(Intent(this, MainActivity3::class.java))
        }
    }

    // Fungsi untuk Generate QR Code - TAMBAHKAN INI
    private fun generateQRCode(data: String): Bitmap? {
        val writer = QRCodeWriter()
        return try {
            val bitMatrix: BitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 500, 500)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: WriterException) {
            e.printStackTrace()
            null
        }
    }

    // Fungsi untuk Convert Bitmap ke Base64 - TAMBAHKAN INI
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
    }

    // Kelas untuk Menambahkan Data ke Database
    inner class AddEmployee(
        private val nis: String,
        private val name: String,
        private val kelamin: String,
        private val alamat: String,
        private val tglLahir: String,
        private val qrCode: String
    ) : AsyncTask<Void, Void, String>() {

        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(
                this@MainActivity2,
                "Menambahkan...",
                "Tunggu...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val paramMap = hashMapOf(
                Konfigurasi.KEY_EMP_ID to nis,
                Konfigurasi.KEY_EMP_NAMA to name,
                Konfigurasi.KEY_EMP_KELAMIN to kelamin,
                Konfigurasi.KEY_EMP_ALAMAT to alamat,
                Konfigurasi.KEY_EMP_TGLLAHIR to tglLahir,
                Konfigurasi.KEY_EMP_FOTO to qrCode
            )

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(Konfigurasi.URL_ADD, paramMap)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            loading.dismiss()
            Toast.makeText(this@MainActivity2, result, Toast.LENGTH_LONG).show()

            // Clear form setelah berhasil
            editTextNis.text.clear()
            editTextName.text.clear()
            editTextAlamat.text.clear()
            editTextTglLahir.text.clear()
            imageViewQRCode.setImageBitmap(null)
            qrBitmap = null
        }
    }
}