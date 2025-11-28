package com.example.myapplication
import Siswa
import SiswaAdapter
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import org.json.JSONArray
import org.json.JSONObject

class MainActivity3 : AppCompatActivity() {
    private lateinit var listView: ListView
    private val siswaList = mutableListOf<Siswa>()
    private lateinit var qrScanLauncher: ActivityResultLauncher<Void?>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.get_students)

        listView = findViewById(R.id.listView)
        val buttonScan: Button = findViewById(R.id.buttonScan)

        // Jalankan async task untuk ambil data
        GetData().execute()

        // Inisialisasi QR Scanner
        qrScanLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            bitmap?.let {
                scanQRCode(InputImage.fromBitmap(it, 0))
            } ?: run {
                Toast.makeText(this, "Gagal mengambil gambar", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol untuk scan QR Code
        buttonScan.setOnClickListener {
            checkCameraPermission()
        }
    }

    override fun onResume() {
        super.onResume()
        siswaList.clear()
        GetData().execute()  // Panggil lagi biar data terbaru ke-load
    }

    inner class GetData : android.os.AsyncTask<Void, Void, String>() {
        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(
                this@MainActivity3,
                "Mengambil Data...",
                "Tunggu Sebentar...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val requestHandler = RequestHandler()
            return requestHandler.sendGetRequest(Konfigurasi.URL_GET_ALL)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            loading.dismiss()

            try {
                if (!result.trim().startsWith("{")) {
                    Toast.makeText(this@MainActivity3, "Respon bukan JSON, cek server!", Toast.LENGTH_LONG).show()
                    return
                }

                val jsonObject = JSONObject(result)
                val jsonArray: JSONArray = jsonObject.getJSONArray("result")

                siswaList.clear()  // Biar data ga numpuk saat refresh

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val nis = obj.getString("nis")
                    val nama = obj.getString("nama_siswa")
                    val jk = obj.getString("gender")
                    val alamat = obj.getString("alamat")
                    val tanggallahir = obj.getString("tanggal_lahir")

                    siswaList.add(Siswa(nis, nama, jk, alamat, tanggallahir))
                }

                val adapter = SiswaAdapter(this@MainActivity3, siswaList, object : SiswaAdapter.OnActionClickListener {
                    override fun onEdit(siswa: Siswa) {
                        val intent = Intent(this@MainActivity3, MainActivity5::class.java)
                        intent.putExtra("nis", siswa.nis)
                        intent.putExtra("nama_siswa", siswa.nama)
                        intent.putExtra("gender", siswa.jk)
                        intent.putExtra("alamat", siswa.alamat)
                        intent.putExtra("tanggal_lahir", siswa.tgllahir)
                        startActivity(intent)
                    }

                    override fun onDelete(siswa: Siswa) {
                        AlertDialog.Builder(this@MainActivity3)
                            .setTitle("Konfirmasi Hapus")
                            .setMessage("Yakin mau hapus ${siswa.nama}?")
                            .setPositiveButton("Hapus") { _, _ ->
                                HapusDataSiswa(siswa.nis).execute()
                            }
                            .setNegativeButton("Batal", null)
                            .show()
                    }
                })
                listView.adapter = adapter

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity3, "Gagal parsing data!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    inner class HapusDataSiswa(private val nis: String) : android.os.AsyncTask<Void, Void, String>() {
        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(
                this@MainActivity3,
                "Menghapus Data...",
                "Tunggu Sebentar...",
                false,
                false
            )
        }

        override fun doInBackground(vararg params: Void?): String {
            val param = HashMap<String, String>()
            param["nis"] = nis

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(Konfigurasi.URL_DELETE_EMP, param)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            loading.dismiss()

            Toast.makeText(this@MainActivity3, result, Toast.LENGTH_SHORT).show()
            siswaList.clear()
            GetData().execute()  // Refresh list setelah hapus
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            qrScanLauncher.launch(null)
        } else {
            Toast.makeText(this, "Izin kamera diperlukan untuk memindai QR", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            qrScanLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun scanQRCode(image: InputImage) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        val scanner = BarcodeScanning.getClient(options)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    val qrData = barcode.rawValue
                    qrData?.let { findSiswaByNIS(it) }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memindai QR Code", Toast.LENGTH_SHORT).show()
            }
    }

    private fun findSiswaByNIS(nis: String) {
        val siswa = siswaList.find { it.nis == nis }

        if (siswa != null) {
            val filteredList = listOf(siswa)
            val adapter = SiswaAdapter(this, filteredList, object : SiswaAdapter.OnActionClickListener {
                override fun onEdit(siswa: Siswa) {
                    Toast.makeText(this@MainActivity3, "Edit ${siswa.nama}", Toast.LENGTH_SHORT).show()
                }

                override fun onDelete(siswa: Siswa) {
                    AlertDialog.Builder(this@MainActivity3)
                        .setTitle("Konfirmasi")
                        .setMessage("Yakin mau hapus ${siswa.nama}?")
                        .setPositiveButton("Hapus") { _, _ ->
                            HapusDataSiswa(siswa.nis).execute()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            })
            listView.adapter = adapter
            Toast.makeText(this, "Data Ditemukan: ${siswa.nama}", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Data tidak ditemukan!", Toast.LENGTH_SHORT).show()
        }
    }
}