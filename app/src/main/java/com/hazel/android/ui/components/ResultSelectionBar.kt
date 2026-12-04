package com.hazel.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hazel.android.R

/** Null means browsing; an empty set is an active selection with nothing ticked. */
internal enum class BulkResultAction {
    ALL, NONE;

    fun <K> apply(picked: Set<K>?, eligible: Set<K>): Set<K>? = when {
        picked == null -> null
        this == ALL -> eligible.toSet()
        else -> emptySet()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <K> ResultSelectionBar(
    eligible: Set<K>,
    picked: Set<K>?,
    onChange: (Set<K>?) -> Unit,
    onReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        if (picked == null) {
            TextButton(onClick = { onChange(emptySet()) }, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.home_select_results))
            }
        } else {
            val selectedCount = picked.count { it in eligible }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    pluralStringResource(R.plurals.batch_selected, selectedCount, selectedCount),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge
                )
                TextButton(onClick = { onChange(null) }) {
                    Text(stringResource(R.string.batch_stop_selecting))
                }
            }
            // Keep the two choices readable on narrow displays and at large font sizes.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    enabled = selectedCount < eligible.size,
                    onClick = { onChange(BulkResultAction.ALL.apply(picked, eligible)) }
                ) { Text(stringResource(R.string.batch_menu_select_all)) }
                TextButton(
                    enabled = selectedCount > 0,
                    onClick = { onChange(BulkResultAction.NONE.apply(picked, eligible)) }
                ) { Text(stringResource(R.string.batch_menu_select_none)) }
            }
            Button(
                enabled = selectedCount > 0,
                onClick = onReview,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.home_review_selected_downloads)) }
        }
    }
}
