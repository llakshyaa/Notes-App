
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun InsertNoteScreen(navHostController: NavHostController, noteId: String) {

    val title = remember { mutableStateOf("") }
    val description = remember { mutableStateOf("") }

    val db = FirebaseFirestore.getInstance()
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val context = LocalContext.current

    // Ensure the user is logged in
    if (uid == null) {
        LaunchedEffect(Unit) {
            Toast.makeText(
                context,
                "Please login first",
                Toast.LENGTH_SHORT
            ).show()

            navHostController.navigate("login") {
                popUpTo("home_screen") {
                    inclusive = true
                }
            }
        }
        return
    }

    // Each user gets their own notes collection
    val notesDBRef = remember(uid) {
        db.collection("users")
            .document(uid)
            .collection("notes")
    }

    // Fetch existing note when updating
    LaunchedEffect(noteId, uid) {
        if (noteId != "new") {
            notesDBRef.document(noteId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val note = document.toObject(Notes::class.java)

                        note?.let {
                            title.value = it.title
                            description.value = it.description
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Note not found",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        "Failed to load note",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorBlack)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(
                text = if (noteId == "new") "Add Note" else "Update Note",
                style = TextStyle(
                    fontSize = 32.sp,
                    color = Color.White
                ),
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
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    color = colorLightGrey
                ),
                placeholder = {
                    Text(
                        "Enter Your Description",
                        style = TextStyle(
                            color = colorLightGrey,
                            fontSize = 16.sp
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
                modifier = Modifier
                    .fillMaxHeight(0.7f)
                    .fillMaxWidth()
            )
        }

        FloatingActionButton(
            onClick = {
                if (
                    title.value.isNotBlank() &&
                    description.value.isNotBlank()
                ) {
                    val documentId = if (noteId == "new") {
                        notesDBRef.document().id
                    } else {
                        noteId
                    }

                    val note = Notes(
                        id = documentId,
                        title = title.value.trim(),
                        description = description.value.trim()
                    )

                    notesDBRef.document(documentId)
                        .set(note)
                        .addOnSuccessListener {
                            Toast.makeText(
                                context,
                                "Note saved",
                                Toast.LENGTH_SHORT
                            ).show()

                            navHostController.popBackStack()
                        }
                        .addOnFailureListener {
                            Toast.makeText(
                                context,
                                "Failed to save note",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                } else {
                    Toast.makeText(
                        context,
                        "Please fill both fields",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = colorRed
        ) {
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "Save"
            )
        }
    }
}
