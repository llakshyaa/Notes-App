package com.example.notesapp.Screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.notesapp.Models.Notes
import com.example.notesapp.ui.theme.colorBlack
import com.example.notesapp.ui.theme.colorGrey
import com.example.notesapp.ui.theme.colorLightGrey
import com.example.notesapp.ui.theme.colorRed
import com.google.firebase.firestore.FirebaseFirestore

@Composable
//@Preview(showBackground = true)
fun InsertNoteScreen(navHostController: NavHostController, noteId: String) {

    val title = remember { mutableStateOf("") }
    val description = remember { mutableStateOf("") }


    val db = FirebaseFirestore.getInstance()
    val notesDBRef = db.collection("notes")
    val context = LocalContext.current

    LaunchedEffect(key1 = noteId) {
        if (noteId != "new") {
            notesDBRef.document(noteId).get().addOnSuccessListener { document ->
                val note = document.toObject(Notes::class.java)
                note?.let {
                    title.value = it.title
                    description.value = it.description
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorBlack)
            .statusBarsPadding()
    )
    {
        Column(modifier = Modifier.padding(15.dp)) {
            Text(
                text = "Add Note",
                style = TextStyle(fontSize = 32.sp, color = Color.White),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = title.value,
                onValueChange = { title.value = it },
                textStyle = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                placeholder = {
                    Text(
                        "Enter Your Title",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorGrey,
                    unfocusedContainerColor = colorGrey,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(corner = CornerSize(15.dp)),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = description.value,
                onValueChange = { description.value = it },
                textStyle = TextStyle(fontSize = 18.sp, color = colorLightGrey),
                placeholder = {
                    Text(
                        "Enter Your Description",
                        style = TextStyle(color = colorLightGrey, fontSize = 16.sp)
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorGrey,
                    unfocusedContainerColor = colorGrey,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(corner = CornerSize(15.dp)),
                modifier = Modifier
                    .fillMaxHeight(0.7f)
                    .fillMaxWidth()
            )


        }
        FloatingActionButton(
            onClick = {
                if (title.value.isNotEmpty() && description.value.isNotEmpty()) {
                    val note = Notes(
                        id = if (noteId == "new") notesDBRef.document().id else noteId,
                        title = title.value,
                        description = description.value
                    )
                    notesDBRef.document(note.id).set(note).addOnSuccessListener {
                        Toast.makeText(context, "Note saved", Toast.LENGTH_SHORT).show()
                        navHostController.popBackStack()
                    }.addOnFailureListener {
                        Toast.makeText(context, "Failed to save note", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Please fill both fields", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = colorRed
        ) {
            Icon(imageVector = Icons.Default.Done, contentDescription = "Save")
        }
    }
}