package com.example.cobafirebase

import android.os.Bundle
import android.util.Log
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cobafirebase.databinding.ActivityMainBinding
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    // Nomor 17 dan 26
    // ArrayList untuk menampung data dalam bentuk Map
    private val dataProvinsi =
        ArrayList<HashMap<String, String>>()

    // Nomor 27
    // Variabel SimpleAdapter
    private lateinit var lvAdapter: SimpleAdapter

    // Nomor 18
    // Inisialisasi Firebase Firestore
    private lateinit var db: FirebaseFirestore

    // View Binding
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        db = FirebaseFirestore.getInstance()

        // Nomor 29
        // Menyiapkan SimpleAdapter
        lvAdapter = SimpleAdapter(
            this,
            dataProvinsi,
            android.R.layout.simple_list_item_2,
            arrayOf("Pro", "Ibu"),
            intArrayOf(
                android.R.id.text1,
                android.R.id.text2
            )
        )

        // Memasang adapter ke ListView
        binding.lvData.adapter = lvAdapter

        // Nomor 21
        // Tombol Simpan
        binding.btSimpan.setOnClickListener {

            val provinsi = binding.etProvinsi.text
                .toString().trim()

            val ibukota = binding.etIbukota.text
                .toString().trim()

            if (provinsi.isEmpty() || ibukota.isEmpty()) {

                Toast.makeText(
                    this,
                    "Silakan isi nama provinsi dan ibukota",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                tambahData(db, provinsi, ibukota)

            }
        }

        // Nomor 36
        // Menghapus data dengan menekan lama item ListView
        binding.lvData.setOnItemLongClickListener {
                parent, view, position, id ->

            val namaProvinsi = dataProvinsi[position]["Pro"]

            if (namaProvinsi != null) {

                db.collection("tbProvinsi")
                    .document(namaProvinsi)
                    .delete()
                    .addOnSuccessListener {

                        Log.d(
                            "Firebase",
                            "$namaProvinsi Berhasil dihapus"
                        )

                        Toast.makeText(
                            this,
                            "$namaProvinsi berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Memperbarui ListView
                        readData(db)

                    }
                    .addOnFailureListener {

                        Log.w(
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

        // Nomor 25
        // Membaca data ketika aplikasi dijalankan
        readData(db)
    }

    // =========================================
    // NOMOR 20
    // FUNCTION TAMBAH DATA KE FIREBASE
    // =========================================

    private fun tambahData(
        db: FirebaseFirestore,
        provinsi: String,
        ibukota: String
    ) {

        val dataBaru = dtProvinsi(
            provinsi,
            ibukota
        )

        db.collection("tbProvinsi")
            .document(dataBaru.provinsi)
            .set(dataBaru)
            .addOnSuccessListener {

                // Mengosongkan EditText
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")

                Log.d(
                    "Firebase",
                    "${dataBaru.provinsi} Berhasil ditambahkan"
                )

                Toast.makeText(
                    this,
                    "Data berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

                // Memperbarui data setelah berhasil disimpan
                readData(db)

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
    // NOMOR 24
    // FUNCTION MEMBACA DATA DARI FIREBASE
    // =========================================

    private fun readData(db: FirebaseFirestore) {

        db.collection("tbProvinsi")
            .get()
            .addOnSuccessListener { result ->

                // Mengosongkan data lama
                dataProvinsi.clear()

                // Mengambil data dari Firestore
                for (item in result) {

                    // Nomor 28
                    // Menggunakan MutableMap / HashMap
                    val dt = HashMap<String, String>()

                    dt["Pro"] =
                        item.getString("provinsi") ?: ""

                    dt["Ibu"] =
                        item.getString("ibukota") ?: ""

                    dataProvinsi.add(dt)
                }

                // Memperbarui tampilan ListView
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
