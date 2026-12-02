package com.c14240128.dompetku

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SemuaTransaksiActivity : AppCompatActivity() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var allList: ArrayList<Transaksi>
    private lateinit var displayList: ArrayList<Transaksi>
    private lateinit var adapter: TransaksiAdapter

    private lateinit var etSearch: EditText
    private lateinit var spinnerFilter: Spinner
    private lateinit var spinnerSort: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_semua_transaksi)

        prefHelper = PrefHelper(this)
        allList = prefHelper.getTransaksiList()
        displayList = ArrayList()

        etSearch = findViewById(R.id.etSearchTransaksi)
        spinnerFilter = findViewById(R.id.spinnerFilterTipe)
        spinnerSort = findViewById(R.id.spinnerSortTransaksi)
        val rv = findViewById<RecyclerView>(R.id.rvSemuaTransaksi)

        val filterOptions = arrayOf("Semua Tipe", "INCOME", "EXPENSE")
        val sortOptions = arrayOf("Terbaru", "Terlama", "Nominal Tertinggi", "Nominal Terendah")

        spinnerFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filterOptions)
        spinnerSort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sortOptions)

        adapter = TransaksiAdapter(
            list = displayList,
            onEdit = { transaksi -> showEditDialog(transaksi) },
            onDelete = { transaksi ->
                allList.removeAll { it.id == transaksi.id }
                prefHelper.saveTransaksiList(allList)
                applyFilterAndSort()
                Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
            }
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilterAndSort()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilterAndSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinnerFilter.onItemSelectedListener = spinnerListener
        spinnerSort.onItemSelectedListener = spinnerListener

        applyFilterAndSort()
    }

    private fun applyFilterAndSort() {
        val keyword = etSearch.text.toString().trim().lowercase()
        val selectedTipe = spinnerFilter.selectedItem.toString()
        val selectedSort = spinnerSort.selectedItem.toString()
        val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())

        var result = allList.filter { trx ->
            val matchTipe = (selectedTipe == "Semua Tipe") || (trx.tipe == selectedTipe)
            val matchKeyword = trx.kategori.lowercase().contains(keyword) ||
                    trx.keterangan.lowercase().contains(keyword)
            matchTipe && matchKeyword
        }

        result = when (selectedSort) {
            "Terbaru" -> result.sortedByDescending { sdf.parse(it.tanggal)?.time ?: 0L }
            "Terlama" -> result.sortedBy { sdf.parse(it.tanggal)?.time ?: 0L }
            "Nominal Tertinggi" -> result.sortedByDescending { it.nominal }
            "Nominal Terendah" -> result.sortedBy { it.nominal }
            else -> result
        }

        displayList.clear()
        displayList.addAll(result)
        adapter.notifyDataSetChanged()
    }

    private fun showEditDialog(existing: Transaksi) {
        val kategoriList = prefHelper.getKategoriList()
            .filter { it.tipe == existing.tipe }
            .map { it.nama }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val spinnerKategori = Spinner(this)
        spinnerKategori.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, kategoriList)
        val idx = kategoriList.indexOf(existing.kategori)
        if (idx >= 0) spinnerKategori.setSelection(idx)

        val etNominal = EditText(this).apply {
            hint = "Nominal (Rp)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(existing.nominal.toString())
        }

        val etKeterangan = EditText(this).apply {
            hint = "Keterangan"
            setText(existing.keterangan)
        }

        val cal = Calendar.getInstance()
        val etTanggal = EditText(this).apply {
            hint = "Tanggal"
            isFocusable = false
            setText(existing.tanggal)
            setOnClickListener {
                DatePickerDialog(this@SemuaTransaksiActivity, { _, year, month, day ->
                    setText("$day/${month + 1}/$year")
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }

        layout.addView(spinnerKategori)
        layout.addView(etNominal)
        layout.addView(etKeterangan)
        layout.addView(etTanggal)

        AlertDialog.Builder(this)
            .setTitle("Ubah Transaksi (${existing.tipe})")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val nominalStr = etNominal.text.toString().trim()
                if (nominalStr.isEmpty()) {
                    Toast.makeText(this, "Nominal wajib diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val target = allList.find { it.id == existing.id }
                target?.apply {
                    nominal = nominalStr.toLong()
                    kategori = spinnerKategori.selectedItem.toString()
                    keterangan = etKeterangan.text.toString().trim()
                    tanggal = etTanggal.text.toString().trim()
                }

                prefHelper.saveTransaksiList(allList)
                applyFilterAndSort()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}