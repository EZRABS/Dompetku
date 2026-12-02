package com.c14240128.dompetku

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class LaporanActivity : AppCompatActivity() {

    private lateinit var prefHelper: PrefHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan)

        prefHelper = PrefHelper(this)

        val spinnerBulan = findViewById<Spinner>(R.id.spinnerBulan)
        val spinnerTahun = findViewById<Spinner>(R.id.spinnerTahun)
        val btnHitung = findViewById<Button>(R.id.btnHitungLaporan)
        val tvPeriode = findViewById<TextView>(R.id.tvPeriodeLaporan)
        val tvIncome = findViewById<TextView>(R.id.tvLaporanIncome)
        val tvExpense = findViewById<TextView>(R.id.tvLaporanExpense)
        val tvSelisih = findViewById<TextView>(R.id.tvLaporanSelisih)

        val namaBulan = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val cal = Calendar.getInstance()
        val tahunSekarang = cal.get(Calendar.YEAR)
        val daftarTahun = (tahunSekarang - 3..tahunSekarang + 1).map { it.toString() }

        spinnerBulan.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, namaBulan)
        spinnerTahun.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarTahun)

        // Set default ke bulan & tahun saat ini
        spinnerBulan.setSelection(cal.get(Calendar.MONTH))
        spinnerTahun.setSelection(daftarTahun.indexOf(tahunSekarang.toString()))

        fun hitungLaporanBulanan() {
            val bulanDipilih = spinnerBulan.selectedItemPosition + 1 // 1..12
            val tahunDipilih = spinnerTahun.selectedItem.toString().toInt()
            val allList = prefHelper.getTransaksiList()

            // Format tanggal tersimpan: "d/M/yyyy"
            val transaksiBulanIni = allList.filter { trx ->
                val parts = trx.tanggal.split("/")
                if (parts.size == 3) {
                    val bulanTrx = parts[1].toIntOrNull()
                    val tahunTrx = parts[2].toIntOrNull()
                    bulanTrx == bulanDipilih && tahunTrx == tahunDipilih
                } else {
                    false
                }
            }

            val totalIncome = transaksiBulanIni.filter { it.tipe == "INCOME" }.sumOf { it.nominal }
            val totalExpense = transaksiBulanIni.filter { it.tipe == "EXPENSE" }.sumOf { it.nominal }
            val selisih = totalIncome - totalExpense

            val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            tvPeriode.text = "Periode: ${namaBulan[bulanDipilih - 1]} $tahunDipilih"
            tvIncome.text = "Total Pemasukan: ${formatRp.format(totalIncome)}"
            tvExpense.text = "Total Pengeluaran: ${formatRp.format(totalExpense)}"
            tvSelisih.text = "Selisih Bersih: ${formatRp.format(selisih)}"
        }

        btnHitung.setOnClickListener { hitungLaporanBulanan() }
        hitungLaporanBulanan()
    }
}