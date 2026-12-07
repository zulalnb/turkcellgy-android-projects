package com.zulalnb.servicehub

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.database

class SignInActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    private lateinit var tilFirstName: TextInputLayout
    private lateinit var etFirstName: TextInputEditText
    private lateinit var tilLastName: TextInputLayout
    private lateinit var etLastName: TextInputEditText
    private lateinit var tilServiceCategory: TextInputLayout
    private lateinit var etServiceCategory: TextInputEditText
    private lateinit var tilEmail: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth
        database = Firebase.database

        bindViews()
        setupListeners()
    }

    private fun bindViews() {
        tilFirstName = findViewById(R.id.tilFirstName)
        etFirstName = findViewById(R.id.etFirstName)
        tilLastName = findViewById(R.id.tilLastName)
        etLastName = findViewById(R.id.etLastName)
        tilServiceCategory = findViewById(R.id.tilServiceCategory)
        etServiceCategory = findViewById(R.id.etServiceCategory)
        tilEmail = findViewById(R.id.tilEmail)
        etEmail = findViewById(R.id.etEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etPassword = findViewById(R.id.etPassword)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupListeners() {
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        etFirstName.doAfterTextChanged { tilFirstName.error = null }
        etLastName.doAfterTextChanged { tilLastName.error = null }
        etServiceCategory.doAfterTextChanged { tilServiceCategory.error = null }
        etEmail.doAfterTextChanged { tilEmail.error = null }
        etPassword.doAfterTextChanged { tilPassword.error = null }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegistration()
                true
            } else {
                false
            }
        }

        btnSave.setOnClickListener {
            attemptRegistration()
        }
    }

    private fun attemptRegistration() {
        if (!validateForm()) return

        val user = User(
            firstName = etFirstName.text?.toString()?.trim().orEmpty(),
            lastName = etLastName.text?.toString()?.trim().orEmpty(),
            serviceCategory = etServiceCategory.text?.toString()?.trim().orEmpty()
        )
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()
        registerUser(email, password, user)
    }

    private fun validateForm(): Boolean {
        val firstName = etFirstName.text?.toString()?.trim().orEmpty()
        val lastName = etLastName.text?.toString()?.trim().orEmpty()
        val serviceCategory = etServiceCategory.text?.toString()?.trim().orEmpty()
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()

        var firstInvalidField: View? = null

        if (firstName.isEmpty()) {
            tilFirstName.error = getString(R.string.error_first_name_required)
            firstInvalidField = etFirstName
        } else {
            tilFirstName.error = null
        }

        if (lastName.isEmpty()) {
            tilLastName.error = getString(R.string.error_last_name_required)
            firstInvalidField = firstInvalidField ?: etLastName
        } else {
            tilLastName.error = null
        }

        if (serviceCategory.isEmpty()) {
            tilServiceCategory.error = getString(R.string.error_service_category_required)
            firstInvalidField = firstInvalidField ?: etServiceCategory
        } else {
            tilServiceCategory.error = null
        }

        when {
            email.isEmpty() -> {
                tilEmail.error = getString(R.string.error_email_required)
                firstInvalidField = firstInvalidField ?: etEmail
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                tilEmail.error = getString(R.string.error_email_invalid)
                firstInvalidField = firstInvalidField ?: etEmail
            }
            else -> tilEmail.error = null
        }

        when {
            password.isEmpty() -> {
                tilPassword.error = getString(R.string.error_password_required)
                firstInvalidField = firstInvalidField ?: etPassword
            }
            password.length < MIN_PASSWORD_LENGTH -> {
                tilPassword.error = getString(R.string.error_password_too_short)
                firstInvalidField = firstInvalidField ?: etPassword
            }
            else -> tilPassword.error = null
        }

        firstInvalidField?.requestFocus()
        return firstInvalidField == null
    }

    private fun registerUser(email: String, password: String, user: User) {
        setLoading(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user ?: auth.currentUser
                    if (firebaseUser == null) {
                        setLoading(false)
                        Toast.makeText(
                            this,
                            R.string.error_registration_failed,
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnCompleteListener
                    }
                    saveUserToDatabase(firebaseUser, user)
                } else {
                    setLoading(false)
                    handleRegistrationError(task.exception)
                }
            }
    }

    // users ve metadata düğümlerini aynı sunucu zaman damgasıyla atomik olarak tek seferde yazar.
    private fun saveUserToDatabase(firebaseUser: FirebaseUser, user: User) {
        val userData = hashMapOf(
            KEY_FIRST_NAME to user.firstName,
            KEY_LAST_NAME to user.lastName,
            KEY_SERVICE_CATEGORY to user.serviceCategory,
            KEY_CREATED_AT to ServerValue.TIMESTAMP
        )
        val updates = hashMapOf(
            "$NODE_USERS/${firebaseUser.uid}" to userData,
            "$NODE_METADATA/$KEY_LATEST_USER_CREATED_AT" to ServerValue.TIMESTAMP,
            "$NODE_METADATA/$KEY_LATEST_USER_ID" to firebaseUser.uid
        )

        database.reference.updateChildren(updates)
            .addOnCompleteListener(this) { dbTask ->
                if (dbTask.isSuccessful) {
                    setLoading(false)
                    Toast.makeText(
                        this,
                        R.string.message_registration_success,
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    rollbackAuthUser(firebaseUser, dbTask.exception)
                }
            }
    }

    // DB kaydı başarısız olursa Auth'ta yetim kullanıcı kalmaması için siler; silme de başarısızsa oturumu kapatır.
    private fun rollbackAuthUser(firebaseUser: FirebaseUser, dbException: Exception?) {
        firebaseUser.delete()
            .addOnCompleteListener(this) { deleteTask ->
                if (!deleteTask.isSuccessful) {
                    auth.signOut()
                }
                setLoading(false)
                val message = dbException?.localizedMessage
                    ?: getString(R.string.error_database_save_failed)
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
    }

    private fun handleRegistrationError(exception: Exception?) {
        when (exception) {
            is FirebaseAuthUserCollisionException -> {
                tilEmail.error = getString(R.string.error_email_already_in_use)
                etEmail.requestFocus()
            }
            is FirebaseAuthWeakPasswordException -> {
                tilPassword.error = getString(R.string.error_password_too_short)
                etPassword.requestFocus()
            }
            is FirebaseAuthInvalidCredentialsException -> {
                tilEmail.error = getString(R.string.error_email_invalid)
                etEmail.requestFocus()
            }
            else -> {
                val message = exception?.localizedMessage
                    ?: getString(R.string.error_registration_failed)
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnSave.isEnabled = !isLoading
        btnSave.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
        progressBar.isVisible = isLoading
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 6
        private const val NODE_USERS = "users"
        private const val NODE_METADATA = "metadata"
        private const val KEY_FIRST_NAME = "firstName"
        private const val KEY_LAST_NAME = "lastName"
        private const val KEY_SERVICE_CATEGORY = "serviceCategory"
        private const val KEY_CREATED_AT = "createdAt"
        private const val KEY_LATEST_USER_CREATED_AT = "latestUserCreatedAt"

        private const val KEY_LATEST_USER_ID = "latestUserId"
    }
}