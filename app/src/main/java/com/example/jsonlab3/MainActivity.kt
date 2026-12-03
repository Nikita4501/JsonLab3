package com.example.jsonlab3

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val parser = ProductJsonParser()
    private var response: ProductResponse? = null
    private val displayed = mutableListOf<Product>()

    private lateinit var adapter: ProductAdapter
    private lateinit var etFilter: EditText
    private lateinit var tvStatus: TextView
    private lateinit var tvMax: TextView
    private lateinit var tvJson: TextView
    private lateinit var jsonScroll: android.view.View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.recycler)
        etFilter = findViewById(R.id.etFilter)
        tvStatus = findViewById(R.id.tvStatus)
        tvMax = findViewById(R.id.tvMax)
        tvJson = findViewById(R.id.tvJson)
        jsonScroll = findViewById(R.id.jsonScroll)
        val etName = findViewById<EditText>(R.id.etName)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etCompany = findViewById<EditText>(R.id.etCompany)
        val etCity = findViewById<EditText>(R.id.etCity)
        val etColors = findViewById<EditText>(R.id.etColors)

        adapter = ProductAdapter(displayed)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Пункты 1–2: читаем data.json из res/raw в строку и разбираем
        try {
            val jsonText = resources.openRawResource(R.raw.data)
                .bufferedReader()
                .use { it.readText() }
            response = parser.parse(jsonText)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.bad_json, e.message ?: ""), Toast.LENGTH_LONG).show()
        }

        showAll()

        // Пункт 3: фильтр – остаются записи с price строго больше введённого числа (проверка: 3990)
        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            val minPrice = etFilter.text.toString().trim().toIntOrNull()
            if (minPrice == null) {
                Toast.makeText(this, R.string.bad_number, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val source = response?.products.orEmpty()
            display(source.filter { it.price > minPrice })
        }

        findViewById<Button>(R.id.btnShowAll).setOnClickListener {
            showAll()
        }

        // Пункт 4: сортировка по полю name по алфавиту
        findViewById<Button>(R.id.btnSort).setOnClickListener {
            display(displayed.sortedBy { it.name })
        }

        // Пункты 6–7: новая запись из EditText, JSON с отступами в Logcat и на экран
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            val name = etName.text.toString().trim()
            val priceText = etPrice.text.toString().trim()
            if (name.isEmpty() || priceText.isEmpty()) {
                Toast.makeText(this, R.string.empty_input, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val price = priceText.toIntOrNull()
            if (price == null) {
                Toast.makeText(this, R.string.bad_number, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val company = etCompany.text.toString().trim()
            val city = etCity.text.toString().trim()
            val colors = etColors.text.toString().split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            // Пункт 8 (доп.): пустые поля поставщика дают supplier = null
            val newProduct = Product(
                id = (response?.products?.maxOfOrNull { it.id } ?: 0) + 1,
                name = name,
                price = price,
                available = true,
                supplier = if (company.isEmpty() && city.isEmpty()) null
                           else Supplier(company, city),
                colors = colors
            )
            val resp = response ?: ProductResponse(emptyList(), 0)
            val updated = resp.copy(products = resp.products + newProduct, total = resp.total + 1)
            response = updated

            val jsonWithIndent = parser.toJson(updated)
            Log.d("JsonLab3", jsonWithIndent)
            tvJson.text = jsonWithIndent
            jsonScroll.visibility = android.view.View.VISIBLE

            showAll()
        }
    }

    private fun showAll() {
        display(response?.products.orEmpty())
    }

    private fun display(list: List<Product>) {
        displayed.clear()
        displayed.addAll(list)
        adapter.notifyDataSetChanged()
        tvStatus.text = getString(R.string.shown_count, list.size)
        showMax()
    }

    // Пункт 5: максимальное значение price и name соответствующей записи в TextView
    private fun showMax() {
        val max = response?.products?.maxByOrNull { it.price }
        tvMax.text = if (max != null) "Максимальная цена: ${max.price} (${max.name})" else "Список пуст"
    }
}
