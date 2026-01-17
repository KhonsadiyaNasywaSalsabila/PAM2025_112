package com.example.nusantaraquest.ui.gameplay.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.nusantaraquest.data.model.StageHint

@Composable
fun HintDialog(
    hint: StageHint,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buka Petunjuk?") },
        text = { Text("Gunakan ${hint.hintCost} XP untuk melihat petunjuk ini?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Buka (-${hint.hintCost} XP)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}