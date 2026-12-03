package com.zulalnb.servicehub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

// Uygulama açılışında tüm hizmet veren kişilerin adı, soyadı ve hizmet konusu listelenecektir.
// Eğer kullanıcı hizmet vermek isterse giriş yapması gerekecektir.
// Ekranda giriş yap butonu bulunacaktır. Bu butona basıldığında kullanıcı giriş ekranı açılacaktır.
// Giriş eposta ve şifre ile olacaktır.
// Giriş ekranında kullanıcıdan ad, soyad ve hizmet bilgileri alınacaktır.
// Giriş yaptıktan sonra ana ekrana geri dönülecek ve giriş yap butonu kaybolacaktır.
// Uygulama açıldığında kullanıcı daha önce giriş yapmışsa otomatik giriş yapmış olacaktır.

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var usersRef: DatabaseReference
    private lateinit var usersQuery: Query
    private lateinit var btnSignIn: Button

    private val users = mutableListOf<User>()

    private val usersListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            users.clear()
            snapshot.children.mapNotNullTo(users) { it.getValue(User::class.java) }
            Toast.makeText(
                this@MainActivity,
                getString(R.string.message_users_updated, users.size),
                Toast.LENGTH_SHORT
            ).show()
        }

        override fun onCancelled(error: DatabaseError) {
            Toast.makeText(
                this@MainActivity,
                getString(R.string.error_database_load_failed, error.message),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth
        getUsers()
        btnSignIn = findViewById(R.id.btnSignIn)

        btnSignIn.setOnClickListener {
            if (auth.currentUser != null) {
                showSignOutDialog()
            } else {
                startActivity(Intent(this, SignInActivity::class.java))
            }
        }
    }

    private fun getUsers() {
        usersRef = Firebase.database.getReference(NODE_USERS)
        usersQuery = usersRef.orderByChild(KEY_CREATED_AT)

        usersQuery.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var users= ArrayList<User>()
                val strList = ArrayList<String>()

                for (userSnapshot in snapshot.children) {
                    // val user = userSnapshot.getValue<User>()
                    // users.add(user!!)
                    strList.add("") // first name + last name + service category
                }

                // lvList.adapter = ArrayAdapter<String>(this@MainActivity, R.layout.support_simple_spinner_dropdown_item, strList)
            }

            override fun onCancelled(error: DatabaseError) {

            }

        })
    }

    override fun onStart() {
        super.onStart()
        updateAuthButton()
        usersQuery.addValueEventListener(usersListener)
    }

    override fun onStop() {
        super.onStop()
        usersQuery.removeEventListener(usersListener)
    }

    private fun updateAuthButton() {
        val isSignedIn = auth.currentUser != null
        btnSignIn.setText(if (isSignedIn) R.string.action_sign_out else R.string.action_sign_in)
    }

    private fun showSignOutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_sign_out_title)
            .setMessage(R.string.dialog_sign_out_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_sign_out) { _, _ ->
                auth.signOut()
                updateAuthButton()
                Toast.makeText(this, R.string.message_signed_out, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    companion object {
        private const val NODE_USERS = "users"
        private const val KEY_CREATED_AT = "createdAt"
    }
}