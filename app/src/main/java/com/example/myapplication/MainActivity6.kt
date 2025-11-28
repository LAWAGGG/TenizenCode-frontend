package com.example.myapplication
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.AsyncTask
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.ByteArrayOutputStream

class MainActivity6 : AppCompatActivity() {
    private lateinit var editTextIdProduk: EditText
    private lateinit var editTextNamaProduk: EditText
    private lateinit var editTextJumlah: EditText
    private lateinit var editTextHarga: EditText
    private lateinit var buttonGenerateQR: Button
    private lateinit var imageViewQRCode: ImageView
    private lateinit var buttonAddProduk: Button
    private lateinit var buttonViewProduk: Button
    private var qrBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.add_produk)

        // Memanggil widget
        editTextIdProduk = findViewById(R.id.editTextIdProduk)
        editTextNamaProduk = findViewById(R.id.editTextNamaProduk)
        editTextJumlah = findViewById(R.id.editTextJumlah)
        editTextHarga = findViewById(R.id.editTextHarga)
        buttonGenerateQR = findViewById(R.id.buttonGenerateQR)
        imageViewQRCode = findViewById(R.id.imageViewQRCode)
        buttonAddProduk = findViewById(R.id.buttonAddProduk)
        buttonViewProduk = findViewById(R.id.buttonViewProduk)

        // Untuk button
        buttonGenerateQR.setOnClickListener {
            val idProduk = editTextIdProduk.text.toString()
            if (idProduk.isNotEmpty()) {
                generateQRCode(idProduk)
            } else {
                Toast.makeText(this, "ID Produk wajib diisi", Toast.LENGTH_SHORT).show()
            }
        }

        buttonAddProduk.setOnClickListener {
            tambahProduk()
        }

//        buttonViewProduk.setOnClickListener {
//            // Ganti ke Activity yang menampilkan produk
//            val intent = Intent(this, MainActivity3::class.java)
//            startActivity(intent)
//        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun generateQRCode(text: String) {
        val writer = MultiFormatWriter()
        try {
            val bitMatrix: BitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }

            qrBitmap = bmp
            imageViewQRCode.setImageBitmap(bmp)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun tambahProduk() {
        val id = editTextIdProduk.text.toString()
        val nama = editTextNamaProduk.text.toString()
        val jumlah = editTextJumlah.text.toString()
        val harga = editTextHarga.text.toString()

        if (id.isEmpty() || nama.isEmpty() || jumlah.isEmpty() || harga.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val qrBase64 = qrBitmap?.let { bitmapToBase64(it) } ?: ""

        class TambahProdukTask : AsyncTask<Void, Void, String>() {
            override fun doInBackground(vararg params: Void?): String {
                val hashMap = HashMap<String, String>()
                hashMap["id"] = id
                hashMap["nama"] = nama
                hashMap["jumlah"] = jumlah
                hashMap["harga"] = harga
                hashMap["barcode"] = qrBase64

                val requestHandler = RequestHandler()
                return requestHandler.sendPostRequest(Konfigurasi.URL_ADD_PRODUK, hashMap)
            }

            override fun onPostExecute(result: String?) {
                super.onPostExecute(result)
                Toast.makeText(applicationContext, result, Toast.LENGTH_LONG).show()
            }
        }

        TambahProdukTask().execute()
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}