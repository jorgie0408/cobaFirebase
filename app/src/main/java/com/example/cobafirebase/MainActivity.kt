package com.example.cobafirebase

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.cobafirebase.databinding.ActivityMainBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File

class MainActivity : AppCompatActivity() {

    // =========================================
    // NOMOR 17
    // KONFIGURASI CLOUDINARY
    // =========================================

    private val cloudinaryCloudName = "fwcwkhab"
    private val unsignedUploadPreset = "ml_default"

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var lvAdapter: SimpleAdapter

    // Wadah data ListView
    private val dataProvinsi =
        ArrayList<HashMap<String, Any>>()

    // URI gambar yang dipilih
    private var imageUri: Uri? = null

    // URI sementara untuk kamera
    private var cameraImageUri: Uri? = null

    companion object {
        private var cloudinaryInitialized = false
    }

    // =========================================
    // NOMOR 20
    // PICK IMAGE FROM GALLERY
    // =========================================

    private val pickImageFromGallery =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {
                imageUri = uri

                binding.ivUpload.setImageURI(uri)

                Toast.makeText(
                    this,
                    "Gambar berhasil dipilih",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // =========================================
    // NOMOR 21
    // TAKE PICTURE
    // =========================================

    private val takePicture =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->

            if (success && cameraImageUri != null) {

                imageUri = cameraImageUri

                binding.ivUpload.setImageURI(cameraImageUri)

                Toast.makeText(
                    this,
                    "Foto berhasil diambil",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                cameraImageUri = null

                Toast.makeText(
                    this,
                    "Gagal mengambil foto",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // =========================================
    // NOMOR 22
    // HELPER UNTUK MENGAMBIL FOTO KAMERA
    // =========================================

    private fun openCamera() {

        try {

            val imageFile = File.createTempFile(
                "foto_provinsi_",
                ".jpg",
                cacheDir
            )

            // Membuat URI yang tidak nullable
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                imageFile
            )

            // Simpan URI ke variabel global
            cameraImageUri = uri

            // Jalankan kamera menggunakan URI
            takePicture.launch(uri)

        } catch (e: Exception) {

            Log.e(
                "Camera",
                e.message.toString()
            )

            Toast.makeText(
                this,
                "Tidak dapat membuka kamera",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // =========================================
    // ON CREATE
    // =========================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        db = FirebaseFirestore.getInstance()

        // =====================================
        // NOMOR 18
        // INISIALISASI CLOUDINARY
        // =====================================

        if (!cloudinaryInitialized) {

            try {

                val config = HashMap<String, Any>()

                config["cloud_name"] = cloudinaryCloudName
                config["secure"] = true

                MediaManager.init(this, config)

                cloudinaryInitialized = true

            } catch (e: Exception) {

                Log.e(
                    "Cloudinary",
                    "Gagal inisialisasi: ${e.message}"
                )
            }
        }

        // =====================================
        // NOMOR 29
        // SIMPLE ADAPTER
        // =====================================

        lvAdapter = SimpleAdapter(
            this,
            dataProvinsi,
            R.layout.list_item_with_image,
            arrayOf("Img", "Pro", "Ibu"),
            intArrayOf(
                R.id.imgLogo,
                R.id.text1,
                R.id.text2
            )
        )

        // =====================================
        // NOMOR 6
        // SET VIEW BINDER UNTUK GLIDE
        // =====================================

        lvAdapter.viewBinder =
            SimpleAdapter.ViewBinder { view, data, _ ->

                if (view.id == R.id.imgLogo) {

                    val imageView = view as ImageView

                    when (data) {

                        is Int -> {
                            Glide.with(this)
                                .load(data)
                                .placeholder(
                                    R.drawable.ic_launcher_background
                                )
                                .error(
                                    R.drawable.ic_launcher_background
                                )
                                .into(imageView)
                        }

                        is String -> {
                            Glide.with(this)
                                .load(data)
                                .placeholder(
                                    R.drawable.ic_launcher_background
                                )
                                .error(
                                    R.drawable.ic_launcher_background
                                )
                                .into(imageView)
                        }

                        else -> {
                            imageView.setImageResource(
                                R.drawable.ic_launcher_background
                            )
                        }
                    }

                    true

                } else {
                    false
                }
            }

        binding.lvData.adapter = lvAdapter

        // =====================================
        // NOMOR 31
        // TOMBOL SIMPAN
        // =====================================

        binding.btSimpan.setOnClickListener {

            val provinsi = binding.etProvinsi.text
                .toString()
                .trim()

            val ibukota = binding.etIbukota.text
                .toString()
                .trim()

            if (provinsi.isEmpty() || ibukota.isEmpty()) {

                Toast.makeText(
                    this,
                    "Silakan isi nama provinsi dan ibu kota",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val selectedImage = imageUri

                if (selectedImage == null) {

                    // Simpan tanpa gambar
                    tambahData(
                        provinsi,
                        ibukota,
                        ""
                    )

                } else {

                    // Upload gambar terlebih dahulu
                    uploadToCloudinary(
                        selectedImage,
                        provinsi,
                        ibukota
                    )
                }
            }
        }

        // =====================================
        // NOMOR 32
        // KLIK GAMBAR UNTUK GALERI / KAMERA
        // =====================================

        binding.ivUpload.setOnClickListener {

            val pilihan = arrayOf(
                "Pilih dari Gallery",
                "Ambil Foto dari Camera"
            )

            AlertDialog.Builder(this)
                .setTitle("Pilih Gambar")
                .setItems(pilihan) { _, which ->

                    when (which) {

                        0 -> {
                            pickImageFromGallery.launch("image/*")
                        }

                        1 -> {
                            openCamera()
                        }
                    }
                }
                .show()
        }

        // =====================================
        // NOMOR 36
        // HAPUS DATA DENGAN LONG CLICK
        // =====================================

        binding.lvData.setOnItemLongClickListener {
                _, _, position, _ ->

            val namaProvinsi =
                dataProvinsi[position]["Pro"]?.toString()

            if (!namaProvinsi.isNullOrEmpty()) {

                db.collection("tbProvinsi")
                    .document(namaProvinsi)
                    .delete()
                    .addOnSuccessListener {

                        Log.d(
                            "Firebase",
                            "$namaProvinsi berhasil dihapus"
                        )

                        Toast.makeText(
                            this,
                            "$namaProvinsi berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        readData()
                    }
                    .addOnFailureListener {

                        Log.e(
                            "Firebase",
                            it.message.toString()
                        )

                        Toast.makeText(
                            this,
                            "Gagal menghapus data",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }

            true
        }

        // =====================================
        // NOMOR 25
        // MEMBACA DATA SAAT APLIKASI DIBUKA
        // =====================================

        readData()
    }

    // =========================================
    // NOMOR 24 - 30
    // UPLOAD GAMBAR KE CLOUDINARY
    // =========================================

    private fun uploadToCloudinary(
        uri: Uri,
        provinsi: String,
        ibukota: String
    ) {

        try {

            MediaManager.get()
                .upload(uri)
                .unsigned(unsignedUploadPreset)
                .callback(object : UploadCallback {

                    // NOMOR 26
                    override fun onStart(requestId: String?) {

                        Log.d(
                            "Cloudinary",
                            "Upload dimulai"
                        )

                        Toast.makeText(
                            this@MainActivity,
                            "Sedang mengupload gambar...",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    // NOMOR 27
                    override fun onProgress(
                        requestId: String?,
                        bytes: Long,
                        totalBytes: Long
                    ) {
                        // Progress upload dapat ditambahkan nanti
                    }

                    // NOMOR 28
                    override fun onSuccess(
                        requestId: String?,
                        resultData: MutableMap<Any?, Any?>?
                    ) {

                        Log.d(
                            "Cloudinary",
                            "Upload berhasil"
                        )

                        val imageUrl =
                            resultData?.get("secure_url")?.toString()
                                ?: ""

                        if (imageUrl.isNotEmpty()) {

                            tambahData(
                                provinsi,
                                ibukota,
                                imageUrl
                            )

                        } else {

                            Toast.makeText(
                                this@MainActivity,
                                "URL gambar tidak ditemukan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    // NOMOR 29
                    override fun onError(
                        requestId: String?,
                        error: ErrorInfo?
                    ) {

                        Log.e(
                            "Cloudinary",
                            "Upload gagal: ${error?.description}"
                        )

                        Toast.makeText(
                            this@MainActivity,
                            "Gagal upload gambar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    // NOMOR 30
                    override fun onReschedule(
                        requestId: String?,
                        error: ErrorInfo?
                    ) {

                        Log.d(
                            "Cloudinary",
                            "Upload dijadwalkan ulang: ${error?.description}"
                        )
                    }

                })
                .dispatch()

        } catch (e: Exception) {

            Log.e(
                "Cloudinary",
                "Kesalahan upload: ${e.message}"
            )

            Toast.makeText(
                this,
                "Terjadi kesalahan saat upload",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // =========================================
    // NOMOR 33
    // TAMBAH DATA KE FIRESTORE
    // =========================================

    private fun tambahData(
        provinsi: String,
        ibukota: String,
        imageUrl: String
    ) {

        val dataBaru = dtProvinsi(
            provinsi,
            ibukota,
            imageUrl
        )

        db.collection("tbProvinsi")
            .document(dataBaru.provinsi)
            .set(dataBaru)
            .addOnSuccessListener {

                Log.d(
                    "Firebase",
                    "${dataBaru.provinsi} berhasil ditambahkan"
                )

                Toast.makeText(
                    this,
                    "Data berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                // Mengosongkan EditText
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")

                // Mengembalikan gambar ke kondisi awal
                binding.ivUpload.setImageResource(
                    R.drawable.ic_launcher_background
                )

                imageUri = null
                cameraImageUri = null

                // Memperbarui ListView
                readData()
            }
            .addOnFailureListener {

                Log.e(
                    "Firebase",
                    it.message.toString()
                )

                Toast.makeText(
                    this,
                    "Gagal menyimpan data",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================
    // NOMOR 35
    // MEMBACA DATA DARI FIRESTORE
    // =========================================

    private fun readData() {

        db.collection("tbProvinsi")
            .get()
            .addOnSuccessListener { result ->

                dataProvinsi.clear()

                for (item in result) {

                    val dt = HashMap<String, Any>()

                    val provinsi =
                        item.getString("provinsi") ?: ""

                    val ibukota =
                        item.getString("ibukota") ?: ""

                    val imageUrl =
                        item.getString("imageUrl") ?: ""

                    dt["Pro"] = provinsi
                    dt["Ibu"] = ibukota

                    // Jika belum memiliki gambar,
                    // gunakan gambar bawaan Android Studio.
                    dt["Img"] = if (imageUrl.isNotEmpty()) {
                        imageUrl
                    } else {
                        R.drawable.ic_launcher_background
                    }

                    dataProvinsi.add(dt)
                }

                lvAdapter.notifyDataSetChanged()

                Log.d(
                    "Firebase",
                    "Data berhasil ditampilkan: ${dataProvinsi.size}"
                )
            }
            .addOnFailureListener {

                Log.e(
                    "Firebase",
                    it.message.toString()
                )

                Toast.makeText(
                    this,
                    "Gagal mengambil data Firebase",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
