package com.example.myapplication

object Konfigurasi {

    // Base URL (sesuaikan dengan alamat IP server)
    private const val BASE_URL = "http://192.168.1.107:8000/"

    // ============================
    // Endpoint URL
    // ============================
    const val URL_ADD = BASE_URL + "tambah_siswa.php"
    const val URL_GET_ALL = BASE_URL + "tampil_siswa.php"
    const val URL_GET_EMP = BASE_URL + "get_siswa_nis.php?nis="
    const val URL_UPDATE_EMP = BASE_URL + "update_siswa.php"
    const val URL_DELETE_EMP = BASE_URL + "hapus_siswa.php?id="

    const val URL_ADD_PRODUK = BASE_URL + "tambah_produk.php"
    const val URL_GET_ALL_PRODUK = BASE_URL + "tampil_produk.php"
    const val URL_UPDATE_EMP_PRODUK = BASE_URL + "update_produk.php"
    const val URL_DELETE_EMP_PRODUK = BASE_URL + "hapus_produk.php?id="

    // ============================
    // Parameter Keys (untuk request ke PHP)
    // ============================
    const val KEY_EMP_ID = "nis"
    const val KEY_EMP_NAMA = "nama_siswa"
    const val KEY_EMP_KELAMIN = "gender"
    const val KEY_EMP_ALAMAT = "alamat"
    const val KEY_EMP_TGLLAHIR = "tanggal_lahir"
    const val KEY_EMP_FOTO = "foto"
    const val KEY_EMP_ID_PRODUK = "id"
    const val KEY_EMP_NAMA_PRODUK = "nama"
    const val KEY_EMP_JUMLAH = "jumlah"
    const val KEY_EMP_HARGA = "harga"
    const val KEY_EMP_BARCODE = "barcode"




    // ============================
    // JSON Tags (untuk parsing response)
    // ============================
    const val TAG_JSON_ARRAY = "result"
    const val TAG_ID = "nis"
    const val TAG_NAMA = "nama_siswa"
    const val TAG_KELAMIN = "gender"
    const val TAG_ALAMAT = "alamat"
    const val TAG_TGLLAHIR = "tanggal_lahir"
    const val TAG_FOTO = "foto"


    // ============================
    // ID (untuk identifikasi data)
    // ============================
    const val EMP_ID = "emp_id"
}
