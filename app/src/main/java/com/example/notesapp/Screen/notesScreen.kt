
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.notesapp.Models.Notes
import com.example.notesapp.ui.theme.colorBlack
import com.example.notesapp.ui.theme.colorGrey
import com.example.notesapp.ui.theme.colorLightGrey
import com.example.notesapp.ui.theme.colorRed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun NoteScreen(navHostController: NavHostController) {

    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    // Logout confirmation state
    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    // Get currently logged-in user's UID
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    // Check whether the user is logged in
    if (uid == null) {
        LaunchedEffect(Unit) {
            navHostController.navigate("login") {
                popUpTo("home_screen") {
                    inclusive = true
                }
            }
        }
        return
    }

    // User-specific Firestore collection
    // Path: users/{uid}/notes/{noteId}
    val notesDBRef = remember(uid) {
        db.collection("users")
            .document(uid)
            .collection("notes")
    }

    val notesList = remember {
        mutableStateListOf<Notes>()
    }

    val dataValue = remember {
        mutableStateOf(false)
    }

    // Listen for changes only in the logged-in user's notes
    DisposableEffect(notesDBRef) {

        val listener = notesDBRef.addSnapshotListener { value, error ->

            if (error == null) {

                val data = value?.toObjects(Notes::class.java)

                notesList.clear()
                dataValue.value = true

                if (data != null) {
                    notesList.addAll(data)
                }

            } else {

                Log.e(
                    "NoteScreen",
                    "Firestore Error: ${error.message}"
                )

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

            // Heading and Logout button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Create Notes",
                    style = TextStyle(
                        fontSize = 28.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                TextButton(
                    onClick = {
                        showLogoutDialog = true
                    }
                ) {
                    Text(
                        text = "Logout",
                        color = colorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (dataValue.value) {

                if (notesList.isEmpty()) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No notes yet. Create your first note!",
                            color = colorLightGrey,
                            fontSize = 16.sp
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        items(notesList) { note ->

                            ListItems(
                                notes = note,
                                notesDBRef = notesDBRef,
                                navHostController = navHostController
                            )
                        }
                    }
                }

            } else {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(50.dp),
                        color = colorRed
                    )
                }
            }
        }

        // Add Note button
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

    // Logout confirmation dialog
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            containerColor = colorGrey,
            title = {
                Text(
                    text = "Logout",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to logout?",
                    color = colorLightGrey
                )
            },
            confirmButton = {

                // Both buttons in one Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                        }
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {

                            showLogoutDialog = false

                            FirebaseAuth.getInstance().signOut()

                            navHostController.navigate("login") {
                                popUpTo("home_screen") {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text(
                            text = "Yes, Logout",
                            color = colorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        )
    }
}


@Composable
fun ListItems(
    notes: Notes,
    notesDBRef: CollectionReference,
    navHostController: NavHostController
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    // Delete confirmation state
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    // Update confirmation state
    var showUpdateDialog by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colorGrey)
    ) {

        Column(
            modifier = Modifier.padding(
                top = 15.dp,
                start = 20.dp,
                end = 10.dp,
                bottom = 20.dp
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.Top
            ) {

                Text(
                    text = notes.title,
                    style = TextStyle(
                        fontSize = 20.sp,
                        color = Color.White
                    ),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Box {

                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More Options",
                        tint = Color.White,
                        modifier = Modifier.clickable {
                            expanded = true
                        }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        },
                        modifier = Modifier.background(Color.White)
                    ) {

                        // Update option
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Update",
                                    color = colorGrey
                                )
                            },
                            onClick = {
                                expanded = false
                                showUpdateDialog = true
                            }
                        )

                        // Delete option
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Delete",
                                    color = colorGrey
                                )
                            },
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
                style = TextStyle(
                    fontSize = 16.sp,
                    color = colorLightGrey
                )
            )
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = colorGrey,
            title = {
                Text(
                    text = "Delete Note",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this note? This action cannot be undone.",
                    color = colorLightGrey
                )
            },
            confirmButton = {

                // Both buttons in one Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {

                            notesDBRef
                                .document(notes.id)
                                .delete()
                                .addOnSuccessListener {

                                    Toast.makeText(
                                        context,
                                        "Note deleted",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener { exception ->

                                    Toast.makeText(
                                        context,
                                        "Failed to delete: ${exception.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            showDeleteDialog = false
                        }
                    ) {
                        Text(
                            text = "Yes, Delete",
                            color = colorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        )
    }

    // Update confirmation dialog
    if (showUpdateDialog) {

        AlertDialog(
            onDismissRequest = {
                showUpdateDialog = false
            },
            containerColor = colorGrey,
            title = {
                Text(
                    text = "Update Note",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Do you want to edit this note?",
                    color = colorLightGrey
                )
            },
            confirmButton = {

                // Both buttons in one Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TextButton(
                        onClick = {
                            showUpdateDialog = false
                        }
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {

                            showUpdateDialog = false

                            navHostController.navigate(
                                "insert_notes/${notes.id}"
                            )
                        }
                    ) {
                        Text(
                            text = "Yes, Update",
                            color = colorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        )
    }
}
