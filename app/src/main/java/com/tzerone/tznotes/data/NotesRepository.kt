package com.tzerone.tznotes.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.tzerone.tznotes.model.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotesRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val notesCol = db.collection("notes")

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _notesReady = MutableStateFlow(false)
    val notesReady: StateFlow<Boolean> = _notesReady.asStateFlow()

    private val _currentUid = MutableStateFlow<String?>(auth.currentUser?.uid)
    val currentUid: StateFlow<String?> = _currentUid.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            _currentUid.value = user.uid
            subscribeToNotes(user.uid)
        } else {
            firebaseAuth.signInAnonymously().addOnFailureListener {
                _syncError.value = "Could not connect — check your connection"
            }
        }
    }

    fun start() {
        auth.addAuthStateListener(authListener)
        val user = auth.currentUser
        if (user != null) {
            _currentUid.value = user.uid
            subscribeToNotes(user.uid)
        } else {
            auth.signInAnonymously().addOnFailureListener {
                _syncError.value = "Could not connect — check your connection"
            }
        }
    }

    fun stop() {
        auth.removeAuthStateListener(authListener)
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    private fun subscribeToNotes(uid: String) {
        listenerRegistration?.remove()
        listenerRegistration = notesCol
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _syncError.value = "Sync error — check your connection"
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc ->
                        Note.fromFirestore(doc.id, doc.data ?: emptyMap())
                    }
                    _notes.value = list
                    _notesReady.value = true
                }
            }
    }

    fun createNote(note: Note) {
        notesCol.document(note.id).set(note.toFirestoreMap())
    }

    fun patchNote(id: String, patch: Map<String, Any?>) {
        notesCol.document(id).set(patch, SetOptions.merge())
    }

    fun batchPatch(ids: List<String>, patch: Map<String, Any?>) {
        if (ids.isEmpty()) return
        val batch = db.batch()
        ids.forEach { id ->
            batch.set(notesCol.document(id), patch, SetOptions.merge())
        }
        batch.commit()
    }

    fun batchDelete(ids: List<String>) {
        if (ids.isEmpty()) return
        val batch = db.batch()
        ids.forEach { id ->
            batch.delete(notesCol.document(id))
        }
        batch.commit()
    }
}
