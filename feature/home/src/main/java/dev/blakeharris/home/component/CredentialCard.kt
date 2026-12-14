package dev.blakeharris.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.blakeharris.designsystem.component.button.DestructiveButton
import dev.blakeharris.designsystem.component.button.PrimaryButton
import dev.blakeharris.designsystem.component.button.SecondaryButton
import dev.blakeharris.home.R
import dev.blakeharris.model.CredentialPreview
import java.text.DateFormat
import java.util.Date

@Composable
internal fun CredentialCard(
    preview: CredentialPreview,
    onViewClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        CredentialCardText(
            name = preview.name,
            createdAt = DateFormat.getDateInstance()
                .format(Date(preview.createdAt)),
            lastUpdated = DateFormat.getDateInstance()
                .format(Date(preview.lastUpdated))
        )
        CredentialCardButtons(
            onViewClick = onViewClick,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick
        )
    }
}

@Composable
private fun CredentialCardText(name: String, createdAt: String, lastUpdated: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.created_on, createdAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.last_updated, lastUpdated),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CredentialCardButtons(
    onViewClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrimaryButton(
            text = stringResource(R.string.view),
            onClick = onViewClick
        )
        SecondaryButton(
            text = stringResource(R.string.edit),
            onClick = onEditClick
        )
        DestructiveButton(
            text = stringResource(R.string.delete),
            onClick = onDeleteClick
        )
    }
}
