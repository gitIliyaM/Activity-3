package otus.gpb.homework.activities

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            populateImage(it)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)
        imageView = findViewById(R.id.imageview_photo)

        imageView.setOnClickListener {
            showImageSourceDialog()
        }

        findViewById<Button>(R.id.button4).setOnClickListener {
            val intent = Intent(this@EditProfileActivity, FillFormActivity::class.java)
            fillFormLauncher.launch(intent)
        }

        findViewById<Toolbar>(R.id.toolbar).apply {
            setNavigationIcon(R.drawable.ic_baseline_add_photo_alternate_24)
            setNavigationOnClickListener {
                recreate()
            }

            inflateMenu(R.menu.menu)
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.send_item -> {
                        openSenderApp()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun showImageSourceDialog() {
        val items = arrayOf("Сделать фото", "Выбрать фото")

        MaterialAlertDialogBuilder(this)
            .setTitle("Выберите действие")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> requestCameraPermission()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun requestCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                showCatImage()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA) -> {
                showPermissionExplanation()
            }
            else -> {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
            }
        }
    }

    private fun showPermissionExplanation() {
        AlertDialog.Builder(this)
            .setTitle("Нужен доступ к камере")
            .setMessage("Чтобы сделать фото для профиля, разрешите доступ к камере")
            .setPositiveButton("Дать доступ") { _, _ ->
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    private fun showCatImage() {
        imageView.setImageResource(R.drawable.cat)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showCatImage()
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
                    showOpenSettingsDialog()
                }
            }
        }
    }

    private fun showOpenSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Доступ к камере запрещен")
            .setMessage("Чтобы использовать камеру, необходимо предоставить разрешение в настройках приложения")
            .setPositiveButton("Открыть настройки") { _, _ ->
                openAppSettings()
            }
            .setCancelable(false)
            .show()
    }

    private fun openAppSettings() {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.parse("package:$packageName")
        startActivity(intent)
    }

    /**
     * Используйте этот метод чтобы отобразить картинку полученную из медиатеки в ImageView
     */
    private fun populateImage(uri: Uri) {
        val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(uri))
        imageView.setImageBitmap(bitmap)
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private val fillFormLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            data?.let {
                val name = it.getStringExtra("name") ?: ""
                val surname = it.getStringExtra("surname") ?: ""
                val age = it.getStringExtra("age") ?: ""

                findViewById<TextView>(R.id.textview_name).text = name
                findViewById<TextView>(R.id.textview_surname).text = surname
                findViewById<TextView>(R.id.textview_age).text = age
            }
        }
    }
    private fun openSenderApp() {
        val name = findViewById<TextView>(R.id.textview_name).text.toString()
        val surname = findViewById<TextView>(R.id.textview_surname).text.toString()
        val age = findViewById<TextView>(R.id.textview_age).text.toString()

        val message = "Имя: $name\nФамилия: $surname\nВозраст: $age"

        val drawable = imageView.drawable
        val bitmap = if (drawable is android.graphics.drawable.BitmapDrawable) {
            drawable.bitmap
        } else {
            val tempBitmap = android.graphics.Bitmap.createBitmap(
                imageView.width,
                imageView.height,
                android.graphics.Bitmap.Config.ARGB_8888
            )
            val canvas = android.graphics.Canvas(tempBitmap)
            drawable.draw(canvas)
            tempBitmap
        }

        val file = File(cacheDir, "profile_image.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }

        val imageUri = androidx.core.content.FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND_MULTIPLE
            type = "image/*"
            putExtra(Intent.EXTRA_TEXT, message)
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(imageUri))
            // Для Telegram
            setPackage("org.telegram.messenger")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            startActivity(shareIntent)
        } catch (e: Exception) {
            val fallbackIntent = Intent.createChooser(
                Intent().apply {
                    action = Intent.ACTION_SEND_MULTIPLE
                    type = "image/*"
                    putExtra(Intent.EXTRA_TEXT, message)
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(imageUri))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                "Поделиться профилем"
            )
            startActivity(fallbackIntent)
        }
    }
    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }
}