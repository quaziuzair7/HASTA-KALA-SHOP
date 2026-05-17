package com.example.hastakalashop

import android.graphics.Color
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.hastakalashop.data.Sale
import com.example.hastakalashop.data.SaleViewModel
import com.example.hastakalashop.databinding.ActivityMainBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SaleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSaveButton()
        setupClearButton()
        setupResetFormButton()
        observeData()
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val selectedItemId = binding.itemGroup.checkedRadioButtonId
            val selectedColorId = binding.colorGroup.checkedRadioButtonId
            val priceStr = binding.etPrice.text.toString()

            if (selectedItemId == -1 || selectedColorId == -1 || priceStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val fullItemText = findViewById<RadioButton>(selectedItemId).text.toString()
            val itemName = if (fullItemText.length > 2) fullItemText.substring(2).trim() else fullItemText
            
            val colorName = findViewById<RadioButton>(selectedColorId).text.toString()
            val price = priceStr.toDoubleOrNull() ?: 0.0

            val sale = Sale(itemName = itemName, color = colorName, price = price)
            viewModel.insert(sale)

            resetForm()
            Toast.makeText(this, "$colorName $itemName logged!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupResetFormButton() {
        binding.btnReset.setOnClickListener {
            resetForm()
            Toast.makeText(this, "Form Cleared", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetForm() {
        binding.etPrice.text?.clear()
        binding.itemGroup.clearCheck()
        binding.colorGroup.clearCheck()
    }

    private fun setupClearButton() {
        binding.btnClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear All History?")
                .setMessage("This will delete all sales and reset your charts. This cannot be undone.")
                .setPositiveButton("Yes, Clear Everything") { _, _ ->
                    viewModel.clearAllSales()
                    binding.pieChart.clear()
                    binding.pieChartColors.clear()
                    binding.barChartQuantity.clear()
                    binding.lineChartPrice.clear()
                    Toast.makeText(this, "Business History Reset", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun observeData() {
        // 1. Best Selling Items (Pie Chart)
        viewModel.bestSellers.observe(this) { items ->
            if (items.isNullOrEmpty()) {
                binding.pieChart.clear()
                binding.barChartQuantity.clear()
                return@observe
            }
            
            val pieEntries = items.map { PieEntry(it.count.toFloat(), it.itemName) }
            val pieDataSet = PieDataSet(pieEntries, "")
            pieDataSet.colors = ColorTemplate.MATERIAL_COLORS.toList() + ColorTemplate.VORDIPLOM_COLORS.toList()
            pieDataSet.valueTextColor = Color.BLACK
            pieDataSet.valueTextSize = 12f
            
            binding.pieChart.data = PieData(pieDataSet)
            binding.pieChart.description.isEnabled = false
            binding.pieChart.centerText = "Top Items"
            binding.pieChart.animateY(800)
            binding.pieChart.invalidate()

            // 2. Quantity Pattern (Bar Chart)
            val barEntries = items.mapIndexed { index, item -> BarEntry(index.toFloat(), item.count.toFloat()) }
            val barDataSet = BarDataSet(barEntries, "Sold")
            barDataSet.color = ContextCompat.getColor(this, R.color.primary)
            
            binding.barChartQuantity.data = BarData(barDataSet)
            binding.barChartQuantity.xAxis.valueFormatter = IndexAxisValueFormatter(items.map { it.itemName })
            binding.barChartQuantity.xAxis.position = XAxis.XAxisPosition.BOTTOM
            binding.barChartQuantity.description.isEnabled = false
            binding.barChartQuantity.animateY(800)
            binding.barChartQuantity.invalidate()
        }

        // 3. Color Performance (Pie Chart) - Updated with new colors
        viewModel.popularColors.observe(this) { colorCounts ->
            if (colorCounts.isNullOrEmpty()) {
                binding.pieChartColors.clear()
                return@observe
            }

            val entries = colorCounts.map { PieEntry(it.count.toFloat(), it.color) }
            val dataSet = PieDataSet(entries, "")
            
            // Explicitly mapping requested color names to vibrant hex codes
            val colors = colorCounts.map { item ->
                when (item.color) {
                    "Red"      -> Color.parseColor("#EF5350")
                    "Blue"     -> Color.parseColor("#42A5F5")
                    "Green"    -> Color.parseColor("#66BB6A")
                    "Pink"     -> Color.parseColor("#F06292")
                    "Lavender" -> Color.parseColor("#CE93D8")
                    "Purple"   -> Color.parseColor("#9C27B0")
                    "Beige"    -> Color.parseColor("#F5F5DC")
                    "Natural"  -> Color.parseColor("#A1887F")
                    else       -> Color.GRAY
                }
            }
            
            dataSet.colors = colors
            dataSet.valueTextColor = Color.BLACK
            dataSet.valueTextSize = 12f
            
            binding.pieChartColors.data = PieData(dataSet)
            binding.pieChartColors.description.isEnabled = false
            binding.pieChartColors.centerText = "Top Colors"
            binding.pieChartColors.animateY(800)
            binding.pieChartColors.invalidate()
        }

        // 4. Income Trend (Line Chart)
        viewModel.allSales.observe(this) { sales ->
            if (sales.isNullOrEmpty()) {
                binding.lineChartPrice.clear()
                binding.tvTotalIncome.text = "Total Weekly Income: ₹0"
                return@observe
            }

            val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
            val groupedData = sales.sortedBy { it.timestamp }.groupBy { sdf.format(Date(it.timestamp)) }
            
            val chartEntries = mutableListOf<Entry>()
            val labels = mutableListOf<String>()
            var index = 0f
            groupedData.forEach { (date, dailySales) ->
                chartEntries.add(Entry(index, dailySales.sumOf { it.price }.toFloat()))
                labels.add(date)
                index++
            }

            val lineDataSet = LineDataSet(chartEntries, "Income Trend")
            lineDataSet.color = ContextCompat.getColor(this, R.color.income_green)
            lineDataSet.setCircleColor(ContextCompat.getColor(this, R.color.income_green))
            lineDataSet.lineWidth = 3f
            lineDataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
            lineDataSet.setDrawFilled(true)
            lineDataSet.fillColor = Color.GREEN
            lineDataSet.fillAlpha = 50

            binding.lineChartPrice.data = LineData(lineDataSet)
            binding.lineChartPrice.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            binding.lineChartPrice.xAxis.position = XAxis.XAxisPosition.BOTTOM
            binding.lineChartPrice.description.isEnabled = false
            binding.lineChartPrice.invalidate()
        }

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        viewModel.getTotalIncomeSince(calendar.timeInMillis).observe(this) { total ->
            binding.tvTotalIncome.text = "Total Weekly Income: ₹${total ?: 0.0}"
        }
    }
}
