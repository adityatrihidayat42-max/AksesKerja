package com.akseskerja.app

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.UserProfile
import com.akseskerja.app.util.Ui

class EditProfileActivity : BaseActivity() {

    private lateinit var nameField: EditText
    private lateinit var emailField: EditText
    private lateinit var phoneField: EditText
    private lateinit var addressField: EditText
    private lateinit var summaryField: EditText
    private lateinit var accessField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        nameField = findViewById(R.id.editName)
        emailField = findViewById(R.id.editEmail)
        phoneField = findViewById(R.id.editPhone)
        addressField = findViewById(R.id.editAddress)
        summaryField = findViewById(R.id.editSummary)
        accessField = findViewById(R.id.editAccessNeeds)

        val profile = store.profile()
        nameField.setText(profile.name)
        emailField.setText(profile.email)
        phoneField.setText(profile.phone)
        addressField.setText(profile.address)
        summaryField.setText(profile.summary)
        accessField.setText(profile.accessNeeds)
        refreshAvatar(profile.name, profile.email)

        nameField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                refreshAvatar(
                    s?.toString().orEmpty().ifBlank { "AksesKerja" },
                    emailField.text.toString()
                )
            }
        })

        findViewById<ImageButton>(R.id.editProfileBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.saveProfile).setOnClickListener { save() }
    }

    private fun refreshAvatar(name: String, email: String) {
        Ui.avatar(
            this,
            findViewById(R.id.editAvatar),
            name.ifBlank { "AksesKerja" },
            email.ifBlank { name }
        )
    }

    private fun save() {
        val name = nameField.text.toString().trim()
        val email = emailField.text.toString().trim()
        if (name.isBlank()) {
            nameField.error = "Nama lengkap wajib diisi"
            nameField.requestFocus()
            return
        }
        if (name.length < 2) {
            nameField.error = "Nama minimal 2 karakter"
            nameField.requestFocus()
            return
        }
        if (!email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            emailField.error = "Format email belum benar"
            emailField.requestFocus()
            return
        }
        store.saveProfile(
            UserProfile(
                name = name,
                email = email,
                phone = phoneField.text.toString().trim(),
                address = addressField.text.toString().trim(),
                summary = summaryField.text.toString().trim(),
                accessNeeds = accessField.text.toString().trim()
            )
        )
        Ui.toast(this, "Profil berhasil diperbarui.")
        finish()
    }
}
