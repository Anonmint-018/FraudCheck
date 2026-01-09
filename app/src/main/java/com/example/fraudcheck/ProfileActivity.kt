package com.example.fraudcheck

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class ProfileActivity : AppCompatActivity() {

    private val PICK_IMAGE = 100
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val imgProfile = findViewById<ImageView>(R.id.imgProfile)
        val btnUpload = findViewById<Button>(R.id.btnUpload)
        val edtName = findViewById<EditText>(R.id.edtName)
        val edtPhone = findViewById<EditText>(R.id.edtPhone)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val txtVersion = findViewById<TextView>(R.id.txtVersion)
        val btnTerms = findViewById<LinearLayout>(R.id.btnTerms)
        val btnPrivacy = findViewById<LinearLayout>(R.id.btnPrivacy)

        val versionName = packageManager.getPackageInfo(packageName, 0).versionName
        txtVersion.text = "FraudGuard v$versionName"

        val prefs = getSharedPreferences("profile", Context.MODE_PRIVATE)

        edtName.setText(prefs.getString("name", ""))
        edtPhone.setText(prefs.getString("phone", ""))
        edtEmail.setText(prefs.getString("email", ""))

        val savedImage = prefs.getString("photo", null)
        if (savedImage != null) {
            val bytes = Base64.decode(savedImage, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            imgProfile.setImageBitmap(bmp)
            imgProfile.clipToOutline = true
        }

        edtName.isEnabled = false
        edtPhone.isEnabled = false
        edtEmail.isEnabled = false
        btnSave.visibility = View.GONE

        btnEdit.setOnClickListener {
            edtName.isEnabled = true
            edtPhone.isEnabled = true
            edtEmail.isEnabled = true
            btnSave.visibility = View.VISIBLE
        }

        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
            btnSave.visibility = View.VISIBLE
        }

        btnSave.setOnClickListener {

            val name = edtName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val phone = edtPhone.text.toString().trim()

            if (name.isEmpty()) {
                edtName.error = "Name is required"
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Enter a valid email"
                return@setOnClickListener
            }

            if (phone.length < 10 || !phone.all { it.isDigit() }) {
                edtPhone.error = "Enter valid phone number"
                return@setOnClickListener
            }

            val localPrefs = getSharedPreferences("profile", Context.MODE_PRIVATE)
            localPrefs.edit().apply {
                putString("name", name)
                putString("phone", phone)
                putString("email", email)
                apply()
            }

            val db = FirebaseFirestore.getInstance()

            val user = hashMapOf(
                "name" to name,
                "email" to email,
                "phone" to phone
            )

            db.collection("users")
                .document()   // <-- NEW doc every save 🚀
                .set(user)
                .addOnSuccessListener {
                    Toast.makeText(this, "Profile Saved ", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "FAILED: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        btnTerms.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
        }

        btnPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyActivity::class.java))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {

            val imgProfile = findViewById<ImageView>(R.id.imgProfile)

            imageUri = data?.data
            val input = contentResolver.openInputStream(imageUri!!)
            val original = BitmapFactory.decodeStream(input)

            val size = minOf(original.width, original.height)
            val startX = (original.width - size) / 2
            val startY = (original.height - size) / 2

            val square = Bitmap.createBitmap(original, startX, startY, size, size)
            val finalBitmap = Bitmap.createScaledBitmap(square, 400, 400, true)

            imgProfile.setImageBitmap(finalBitmap)
            imgProfile.clipToOutline = true
        }
    }
}
