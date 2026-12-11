package com.akseskerja.app.ui.pages

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.data.DummyData
import com.akseskerja.app.data.Job
import com.akseskerja.app.data.JobFilters
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.repository.JobRepository
import com.akseskerja.app.ui.JobViews
import com.akseskerja.app.ui.MainNavigator
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.util.Ui

class JobsPage(
    private val activity: Activity,
    private val store: LocalStore,
    private val navigator: MainNavigator
) : MainPage {

    override val view: View =
        LayoutInflater.from(activity).inflate(R.layout.page_jobs, null, false)

    private val jobRepository = JobRepository(store)
    private val searchInput: EditText = view.findViewById(R.id.jobSearchInput)
    private val savedOnlyCheck: CheckBox = view.findViewById(R.id.savedOnlyCheck)
    private val listView: ListView = view.findViewById(R.id.jobsList)
    private val subtitle: TextView = view.findViewById(R.id.jobsSubtitle)
    private val filterSummary: TextView = view.findViewById(R.id.filterSummary)
    private val resetFilters: TextView = view.findViewById(R.id.resetFilters)
    private val filterBadge: TextView = view.findViewById(R.id.filterBadge)
    private val categoryContainer: LinearLayout = view.findViewById(R.id.quickCategoryContainer)

    private val categoryChips = mutableMapOf<String, TextView>()
    private var filters = JobFilters()
    private var savedOnly = false
    private var suppressWatcher = false

    init {
        listView.emptyView = view.findViewById(R.id.jobsEmpty)
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (suppressWatcher) return
                filters = filters.copy(query = s?.toString().orEmpty())
                load()
            }
        })
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                load()
                true
            } else {
                false
            }
        }
        savedOnlyCheck.setOnCheckedChangeListener { _, checked ->
            savedOnly = checked
            load()
        }
        view.findViewById<ImageButton>(R.id.filterButton).setOnClickListener {
            showFilterDialog()
        }
        resetFilters.setOnClickListener { resetAllFilters() }
        buildCategoryChips()
    }

    override fun onShow() {
        load()
    }

    fun prepare(query: String, category: String) {
        suppressWatcher = true
        searchInput.setText(query)
        searchInput.setSelection(searchInput.text.length)
        suppressWatcher = false
        filters = filters.copy(query = query, category = category)
        syncCategoryChips()
        load()
    }

    private fun buildCategoryChips() {
        categoryContainer.removeAllViews()
        val categories = listOf("Semua kategori") + DummyData.quickCategories
        categories.forEach { category ->
            val chip = Ui.chip(activity, category, false) {
                val newCategory = if (filters.category == category) "Semua kategori" else category
                filters = filters.copy(category = newCategory)
                syncCategoryChips()
                load()
            }
            categoryChips[category] = chip
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = Ui.dp(activity, 8)
            categoryContainer.addView(chip, params)
        }
        syncCategoryChips()
    }

    private fun syncCategoryChips() {
        categoryChips.forEach { (category, chip) ->
            Ui.applyChipState(activity, chip, filters.category == category)
        }
    }

    private fun load() {
        val results = jobRepository.filter(filters, savedOnly)
        listView.adapter = JobAdapter(results)
        subtitle.text = when {
            results.isEmpty() -> "Tidak ada lowongan yang cocok"
            filters.activeCount == 0 && !savedOnly && filters.query.isBlank() ->
                "${results.size} lowongan tersedia untukmu"
            else -> "${results.size} lowongan ditemukan"
        }
        updateFilterSummary()
    }

    private fun updateFilterSummary() {
        val active = filters.activeCount
        val parts = buildList {
            if (filters.location != "Semua lokasi") add(filters.location)
            if (filters.category != "Semua kategori") add(filters.category)
            if (filters.type != "Semua jenis") add(filters.type)
            if (filters.salary != "Semua gaji") add(filters.salary)
        }
        val visible = active > 0
        filterSummary.visibility = if (visible) View.VISIBLE else View.GONE
        resetFilters.visibility = if (visible) View.VISIBLE else View.GONE
        filterSummary.text = "Filter aktif: ${parts.joinToString(" • ")}"
        filterSummary.contentDescription = filterSummary.text
        filterBadge.visibility = if (visible) View.VISIBLE else View.GONE
        filterBadge.text = active.toString()
    }

    private fun showFilterDialog() {
        val dialogView = LayoutInflater.from(activity)
            .inflate(R.layout.dialog_filter, null, false)
        val locationSpinner = dialogView.findViewById<Spinner>(R.id.filterLocationSpinner)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.filterCategorySpinner)
        val typeSpinner = dialogView.findViewById<Spinner>(R.id.filterTypeSpinner)
        val salarySpinner = dialogView.findViewById<Spinner>(R.id.filterSalarySpinner)

        setupSpinner(locationSpinner, DummyData.locations, filters.location)
        setupSpinner(categorySpinner, DummyData.categories, filters.category)
        setupSpinner(typeSpinner, DummyData.types, filters.type)
        setupSpinner(salarySpinner, DummyData.salaryRanges, filters.salary)

        AlertDialog.Builder(activity)
            .setTitle("Filter lowongan")
            .setView(dialogView)
            .setNegativeButton("Batal", null)
            .setNeutralButton("Reset") { _, _ -> resetAllFilters() }
            .setPositiveButton("Terapkan") { _, _ ->
                filters = filters.copy(
                    location = locationSpinner.selectedItem.toString(),
                    category = categorySpinner.selectedItem.toString(),
                    type = typeSpinner.selectedItem.toString(),
                    salary = salarySpinner.selectedItem.toString()
                )
                syncCategoryChips()
                load()
            }
            .show()
    }

    private fun setupSpinner(spinner: Spinner, values: List<String>, selected: String) {
        val adapter = ArrayAdapter(
            activity,
            R.layout.item_spinner,
            values
        )
        adapter.setDropDownViewResource(R.layout.item_spinner)
        spinner.adapter = adapter
        val index = values.indexOf(selected)
        spinner.setSelection(if (index >= 0) index else 0)
    }

    private fun resetAllFilters() {
        suppressWatcher = true
        searchInput.setText("")
        suppressWatcher = false
        filters = JobFilters()
        savedOnlyCheck.isChecked = false
        syncCategoryChips()
        load()
    }

    private fun hideKeyboard() {
        val manager = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        manager?.hideSoftInputFromWindow(searchInput.windowToken, 0)
    }

    private fun toggleBookmark(jobId: String, button: ImageButton) {
        val saved = jobRepository.toggleSaved(jobId)
        JobViews.applyBookmarkIcon(button, saved)
        Ui.toast(
            activity,
            if (saved) "Lowongan disimpan ke daftar tersimpan." else "Lowongan dihapus dari tersimpan."
        )
        if (savedOnly && !saved) {
            load()
        }
    }

    private inner class JobAdapter(private val items: List<Job>) : BaseAdapter() {

        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Job = items[position]
        override fun getItemId(position: Int): Long = items[position].id.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView ?: LayoutInflater.from(activity)
                .inflate(R.layout.item_job, parent, false)
            val job = items[position]
            JobViews.bind(
                row,
                job,
                jobRepository.isSaved(job.id),
                onOpen = { navigator.openJobDetail(job.id) },
                onBookmark = { button, _ -> toggleBookmark(job.id, button) }
            )
            return row
        }
    }
}
