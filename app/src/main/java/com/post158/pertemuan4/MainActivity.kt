package com.post158.pertemuan4

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etNIK: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRT: EditText
    private lateinit var etRW: EditText
    private lateinit var rbLaki: RadioButton
    private lateinit var rbPerempuan: RadioButton
    private lateinit var radioGroup: RadioGroup
    private lateinit var spStatus: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var tvOutput: TextView

    private val daftarWarga = mutableListOf<String>()
    private val PREFS_NAME = "data_warga"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi View
        etNama = findViewById(R.id.etNama)
        etNIK = findViewById(R.id.etNIK)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRT = findViewById(R.id.etRT)
        etRW = findViewById(R.id.etRW)
        rbLaki = findViewById(R.id.rbLaki)
        rbPerempuan = findViewById(R.id.rbPerempuan)
        radioGroup = findViewById(R.id.radioGender)
        spStatus = findViewById(R.id.spStatus)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        tvOutput = findViewById(R.id.tvOutput)

        // Spinner Status
        val statusList = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter = adapter

        // Load data tersimpan
        loadData()

        btnSimpan.setOnClickListener { simpanData() }
        btnReset.setOnClickListener { hapusSemuaData() }
    }

    private fun simpanData() {
        val nama = etNama.text.toString().trim()
        val nik = etNIK.text.toString().trim()
        val kabupaten = etKabupaten.text.toString().trim()
        val kecamatan = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt = etRT.text.toString().trim()
        val rw = etRW.text.toString().trim()
        val status = spStatus.selectedItem.toString()

        val gender = when {
            rbLaki.isChecked -> "Laki-Laki"
            rbPerempuan.isChecked -> "Perempuan"
            else -> ""
        }

        // Validasi wajib isi
        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty()
            || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || gender.isEmpty()
        ) {
            Toast.makeText(this, "Semua data wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val data =
            "${daftarWarga.size + 1}. $nama ($gender) - $status\nNIK: $nik\nAlamat: RT $rt/RW $rw, $desa, $kecamatan, $kabupaten"

        daftarWarga.add(data)
        tvOutput.text = daftarWarga.joinToString("\n\n")

        // Simpan ke SharedPreferences
        saveToPrefs()

        Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
        resetForm()
    }

    private fun resetForm() {
        etNama.text.clear()
        etNIK.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRT.text.clear()
        etRW.text.clear()
        radioGroup.clearCheck()
        spStatus.setSelection(0)
    }

    private fun hapusSemuaData() {
        daftarWarga.clear()
        tvOutput.text = ""
        saveToPrefs()
        resetForm()
        Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
    }

    private fun saveToPrefs() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putStringSet("warga_set", daftarWarga.toSet())
        editor.apply()
    }

    private fun loadData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dataSet = prefs.getStringSet("warga_set", emptySet())
        daftarWarga.clear()
        daftarWarga.addAll(dataSet ?: emptySet())

        // Urutkan ulang biar tampil rapi
        tvOutput.text = daftarWarga.sortedBy { it }.joinToString("\n\n")
    }
}