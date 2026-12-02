package com.zulalnb.personjson

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val people = createPeople()
        val gson = Gson()

        // Serialization: Convert a list of Person objects to a JSON array.
        val peopleJson = gson.toJson(people)
        Log.d("PersonJson", "Serialized JSON: $peopleJson")

        // Deserialization: Convert the JSON array back to a list of Person objects.
        val peopleListType = object : TypeToken<ArrayList<Person>>() {}.type
        val deserializedPeople: ArrayList<Person> = gson.fromJson(
            peopleJson,
            peopleListType
        )
        Log.d("PersonJson", "Deserialized people: $deserializedPeople")
    }

    private fun createPeople(): ArrayList<Person> {
        val people = arrayListOf(
            Person("John", "Doe"),
            Person("James", "Wick")
        )
        return people
    }
}

data class Person(
    var firstName: String,
    var lastName: String
)