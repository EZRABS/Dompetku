package com.c14240128.dompetku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var tvSaldoUtama: TextView

    private lateinit var tvDashIncome: TextView
    private lateinit var tvDashExpense: TextView
    private lateinit var tvDashJumlahTrx: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefHelper = PrefHelper(this)
        tvSaldoUtama = findViewById(R.id.tvSaldoUtama)

        tvDashIncome = findViewById(R.id.tvDashIncome)
        tvDashExpense = findViewById(R.id.tvDashExpense)
        tvDashJumlahTrx = findViewById(R.id.tvDashJumlahTrx)

        findViewById<Button>(R.id.btnMenuLaporan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }

        findViewById<Button>(R.id.btnMenuSemuaTransaksi).setOnClickListener {
            startActivity(Intent(this, SemuaTransaksiActivity::class.java))
        }

        findViewById<Button>(R.id.btnMenuKategori).setOnClickListener {
            startActivity(Intent(this, KategoriActivity::class.java))
        }

        findViewById<Button>(R.id.btnMenuIncome).setOnClickListener {
            val intent = Intent(this, TransaksiActivity::class.java)
            intent.putExtra("TIPE_TRANSAKSI", "INCOME")
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnMenuExpense).setOnClickListener {
            val intent = Intent(this, TransaksiActivity::class.java)
            intent.putExtra("TIPE_TRANSAKSI", "EXPENSE")
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateDashboard()
    }

    private fun updateDashboard() {
        val list = prefHelper.getTransaksiList()
        val totalIncome = list.filter { it.tipe == "INCOME" }.sumOf { it.nominal }
        val totalExpense = list.filter { it.tipe == "EXPENSE" }.sumOf { it.nominal }
        val saldo = totalIncome - totalExpense

        val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        tvSaldoUtama.text = formatRp.format(saldo)
        tvDashIncome.text = formatRp.format(totalIncome)
        tvDashExpense.text = formatRp.format(totalExpense)
        tvDashJumlahTrx.text = "Total Transaksi Tercatat: ${list.size}"
    }
}