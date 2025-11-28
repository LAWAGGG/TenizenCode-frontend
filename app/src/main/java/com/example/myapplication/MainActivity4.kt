//package com.example.myapplication
//
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.Color
//import android.os.AsyncTask
//import android.os.Bundle
//import android.util.Base64
//import android.widget.*
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.google.zxing.BarcodeFormat
//import com.google.zxing.MultiFormatWriter
//import com.google.zxing.common.BitMatrix
//import java.io.ByteArrayOutputStream
//
//class MainActivity4 : AppCompatActivity() {
//
//    lateinit var editTextIdProduk: EditText
//    lateinit var editTextNamaProduk: EditText
//    lateinit var editTextJumlah: EditText
//    lateinit var editTextHarga: EditText
//
//    lateinit var buttonGenerateQR: Button
//    lateinit var imageViewQRCode: ImageView
//    lateinit var buttonAddProduk: Button
//    lateinit var buttonViewProduk: Button
//
//    var qrBitmap: Bitmap? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.edit_student)
//
//        // 🧩 Inisialisasi Widget
//        editTextIdProduk = findViewById(R.id.editTextIdProduk)
//        editTextNamaProduk = findViewById(R.id.editTextNamaProduk)
//        editTextJumlah = findViewById(R.id.editTextJumlah)
//        editTextHarga = findViewById(R.id.editTextHarga)
//
//        buttonGenerateQR = findViewById(R.id.buttonGenerateQR)
//        imageViewQRCode = findViewById(R.id.imageViewQRCode)
//        buttonAddProduk = findViewById(R.id.buttonAddProduk)
//        buttonViewProduk = findViewById(R.id.buttonViewProduk)
//
//        // 📌 Generate QR Code
//        buttonGenerateQR.setOnClickListener {
//            val idProduk = editTextIdProduk.text.toString()
//            if (idProduk.isNotEmpty()) {
//                generateQRCode(idProduk)
//            } else {
//                Toast.makeText(this, "ID Produk wajib diisi", Toast.LENGTH_SHORT).show()
//            }
//        }
//
//        // ➕ Tambahkan Produk
//        buttonAddProduk.setOnClickListener {
//            tambahProduk()
//        }
//
//        // 🔍 Lihat produk
//        buttonViewProduk.setOnClickListener {
//            startActivity(Intent(this, MainActivity8::class.java))
//        }
//
//        // Padding untuk status/navigation bar
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//
//    // =========================================================
//    // 🔳 Generate QR Code
//    // =========================================================
//    private fun generateQRCode(text: String) {
//        val writer = MultiFormatWriter()
//
//        try {
//            val matrix: BitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
//            val width = matrix.width
//            val height = matrix.height
//
//            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
//
//            for (x in 0 until width) {
//                for (y in 0 until height) {
//                    bmp.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
//                }
//            }
//
//            qrBitmap = bmp
//            imageViewQRCode.setImageBitmap(bmp)
//
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    // =========================================================
//    // ➕ Tambah Produk ke Database
//    // =========================================================
//    private fun tambahProduk() {
//        val id = editTextIdProduk.text.toString()
//        val nama = editTextNamaProduk.text.toString()
//        val jumlah = editTextJumlah.text.toString()
//        val harga = editTextHarga.text.toString()
//
//        if (id.isEmpty() || nama.isEmpty() || jumlah.isEmpty() || harga.isEmpty()) {
//            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val qrBase64 = qrBitmap?.let { bitmapToBase64(it) } ?: ""
//
//        // AsyncTask untuk kirim data
//        class TambahProdukTask : AsyncTask<Void, Void, String>() {
//
//            override fun doInBackground(vararg params: Void?): String {
//                val map = HashMap<String, String>()
//                map["id"] = id
//                map["nama_produk"] = nama
//                map["jumlah"] = jumlah
//                map["harga"] = harga
//                map["barcode"] = qrBase64
//
//                val handler = RequestHandler()
//                return handler.sendPostRequest(Konfigurasi.URL_ADD_PRODUK, map)
//            }
//
//            override fun onPostExecute(result: String?) {
//                super.onPostExecute(result)
//                Toast.makeText(applicationContext, result, Toast.LENGTH_LONG).show()
//            }
//        }
//
//        TambahProdukTask().execute()
//    }
//
//    // =========================================================
//    // 🔄 Convert Bitmap ke Base64
//    // =========================================================
//    private fun bitmapToBase64(bitmap: Bitmap): String {
//        val output = ByteArrayOutputStream()
//        bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
//        return Base64.encodeToString(output.toByteArray(), Base64.DEFAULT)
//    }
//}
