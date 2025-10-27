package otus.gpb.homework.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class FillFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fill_form)

        val nameEditText = findViewById<EditText>(R.id.edittext_name)
        val surnameEditText = findViewById<EditText>(R.id.edittext_surname)
        val ageEditText = findViewById<EditText>(R.id.edittext_age)
        val applyButton = findViewById<Button>(R.id.button_apply)

        applyButton.setOnClickListener {
            val name = nameEditText.text.toString()
            val surname = surnameEditText.text.toString()
            val age = ageEditText.text.toString()

            val resultIntent = Intent().apply {
                putExtra("name", name)
                putExtra("surname", surname)
                putExtra("age", age)
            }

            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}