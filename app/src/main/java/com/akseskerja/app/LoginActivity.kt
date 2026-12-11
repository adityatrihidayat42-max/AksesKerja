package com.akseskerja.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.util.Ui

class LoginActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (store.loggedIn) {
            openMain()
            return
        }
        setContentView(R.layout.activity_login)
        bind()
    }

    private fun bind() {
        val email = findViewById<EditText>(R.id.loginEmail)
        val password = findViewById<EditText>(R.id.loginPassword)
        val showPassword = findViewById<CheckBox>(R.id.showPassword)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val forgot = findViewById<TextView>(R.id.forgotPassword)
        val fillDemo = findViewById<TextView>(R.id.fillDemo)
        val goRegister = findViewById<Button>(R.id.goRegister)

        showPassword.setOnCheckedChangeListener { _, checked ->
            val cursor = password.selectionEnd
            password.transformationMethod = if (checked) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            password.setSelection(cursor.coerceAtMost(password.text.length))
        }

        fillDemo.setOnClickListener {
            email.setText(LocalStore.DEMO_EMAIL)
            password.setText(LocalStore.DEMO_PASSWORD)
            password.setSelection(password.text.length)
            Ui.toast(this, "Akun demo terisi. Ketuk Masuk untuk melanjutkan.")
        }

        loginButton.setOnClickListener { attemptLogin(email, password) }
        password.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_GO) {
                attemptLogin(email, password)
                true
            } else {
                false
            }
        }

        forgot.setOnClickListener { showForgotDialog() }
        goRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin(emailField: EditText, passwordField: EditText) {
        val email = emailField.text.toString().trim()
        val password = passwordField.text.toString()
        if (email.isBlank()) {
            emailField.error = "Email wajib diisi"
            emailField.requestFocus()
            return
        }
        if (password.isBlank()) {
            passwordField.error = "Kata sandi wajib diisi"
            passwordField.requestFocus()
            return
        }
        if (store.authenticate(email, password)) {
            openMain()
        } else {
            passwordField.error = "Email atau kata sandi tidak cocok"
            Ui.toast(this, "Periksa kembali email dan kata sandi. Gunakan akun demo jika belum mendaftar.")
        }
    }

    private fun showForgotDialog() {
        val message = if (store.hasAccount) {
            "Pemulihan kata sandi belum tersedia pada prototipe ini. Kata sandi disimpan secara lokal di perangkat. " +
                "Kamu dapat membuat akun baru melalui halaman pendaftaran."
        } else {
            "Prototipe ini menggunakan akun demo:\n\n${LocalStore.DEMO_EMAIL}\n${LocalStore.DEMO_PASSWORD}\n\n" +
                "Isi otomatis dapat digunakan pada layar masuk."
        }
        AlertDialog.Builder(this)
            .setTitle("Lupa kata sandi?")
            .setMessage(message)
            .setPositiveButton("Mengerti", null)
            .show()
    }

    private fun openMain() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
