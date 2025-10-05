package com.example.notesapp.Screen

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavHostController
import com.example.notesapp.Models.Notes
import com.example.notesapp.ui.theme.colorBlack
import com.example.notesapp.ui.theme.colorGrey
import com.example.notesapp.ui.theme.colorLightGrey
import com.example.notesapp.ui.theme.colorRed
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun NoteScreen(navHostController: NavHostController) {

    val db = FirebaseFirestore.getInstance()
    val notesDBRef = db.collection("notes")

    val notesList = remember { mutableStateListOf<Notes>() }
    val dataValue = remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = notesDBRef.addSnapshotListener { value, error ->
            if (error == null) {
                val data = value?.toObjects(Notes::class.java)
                notesList.clear()
                dataValue.value = true
                if (data != null) {
                    notesList.addAll(data)
                }
            } else {
                Log.e("NoteScreen", "Firestore Error: ${error.message}")
                dataValue.value = false
            }
        }
        onDispose {
            listener.remove()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorBlack)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Create Notes",
                style = TextStyle(fontSize = 32.sp, color = Color.White),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (dataValue.value) {
                LazyColumn {
                    items(notesList) { note ->
                        ListItems(notes = note, notesDBRef = notesDBRef,navHostController)
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(50.dp)
                            .align(Alignment.Center)
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                navHostController.navigate("insert_notes/new")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(50.dp),
            containerColor = colorRed
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Note",
                tint = Color.White
            )
        }
    }
}

@Composable
fun ListItems(notes: Notes, notesDBRef: CollectionReference,navHostController: NavHostController) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .clip(shape = RoundedCornerShape(20.dp))
            .background(colorGrey)
    ) {


        Column(
            modifier = Modifier
                .padding(top = 15.dp, start = 20.dp, end = 10.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = notes.title,
                    style = TextStyle(fontSize = 20.sp, color = Color.White),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Box { // Wrap icon in a Box
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More Options",
                        tint = Color.White,
                        modifier = Modifier.clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Update", color = colorGrey) },
                            onClick = {
                                expanded = false
                                navHostController.navigate("insert_notes/${notes.id}")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = colorGrey) },
                            onClick = {
                                expanded = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }



            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notes.description,
                style = TextStyle(fontSize = 16.sp, color = colorLightGrey)
            )
        }
    }

    // ✅ AlertDialog for confirming delete
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Note") },
            text = { Text("Are you sure you want to delete this note?") },
            confirmButton = {
                TextButton(onClick = {
                    notesDBRef.document(notes.id).delete()
                        .addOnSuccessListener {
                            Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show()
                        }
                    showDeleteDialog = false
                }) {
                    Text("Yes", color = colorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
