package com.akseskerja.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.util.Ui

class RegisterActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (store.loggedIn) {
            openMain()
            return
        }
        setContentView(R.layout.activity_register)
        bind()
    }

    private fun bind() {
        val name = findViewById<EditText>(R.id.registerName)
        val email = findViewById<EditText>(R.id.registerEmail)
        val phone = findViewById<EditText>(R.id.registerPhone)
        val password = findViewById<EditText>(R.id.registerPassword)
        val confirm = findViewById<EditText>(R.id.registerConfirm)
        val terms = findViewById<CheckBox>(R.id.termsCheck)
        val register = findViewById<Button>(R.id.registerButton)
        val back = findViewById<TextView>(R.id.registerBack)

        back.setOnClickListener { finish() }

        register.setOnClickListener {
            val nameValue = name.text.toString().trim()
            val emailValue = email.text.toString().trim()
            val phoneValue = phone.text.toString().trim()
            val passwordValue = password.text.toString()
            val confirmValue = confirm.text.toString()

            if (nameValue.isBlank()) {
                name.error = "Nama lengkap wajib diisi"
                name.requestFocus()
                return@setOnClickListener
            }
            if (!emailValue.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
                email.error = "Format email belum benar"
                email.requestFocus()
                return@setOnClickListener
            }
            if (phoneValue.isNotEmpty() && !phoneValue.matches(Regex("^[0-9+\\-() ]{8,20}$"))) {
                phone.error = "Nomor telepon belum valid"
                phone.requestFocus()
                return@setOnClickListener
            }
            if (passwordValue.length < 6) {
                password.error = "Kata sandi minimal 6 karakter"
                password.requestFocus()
                return@setOnClickListener
            }
            if (passwordValue != confirmValue) {
                confirm.error = "Kata sandi tidak sama"
                confirm.requestFocus()
                return@setOnClickListener
            }
            if (!terms.isChecked) {
                Ui.toast(this, "Centang persetujuan ketentuan layanan terlebih dahulu.")
                return@setOnClickListener
            }

            val error = store.registerUser(nameValue, emailValue, passwordValue)
            if (error != null) {
                Ui.toast(this, error)
                return@setOnClickListener
            }
            store.phone = phoneValue
            store.onboarded = true
            AlertDialog.Builder(this)
                .setTitle("Akun berhasil dibuat")
                .setMessage("Selamat datang di AksesKerja, $nameValue! Kamu bisa melengkapi profil dan membuat CV kapan saja.")
                .setCancelable(false)
                .setPositiveButton("Mulai") { _, _ -> openMain() }
                .show()
        }
    }

    private fun openMain() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
