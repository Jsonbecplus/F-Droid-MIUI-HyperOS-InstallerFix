package org.fdroid.ui.settings

import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.fdroid.R
import org.fdroid.ui.FDroidContent

/** Matches the usual Java/Android package name format, e.g. `com.example.installer`. */
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)*$")

@Composable
fun InstallerPackageDialog(
  initialPackageName: String,
  onSave: (String) -> Unit,
  onDismissRequest: () -> Unit,
) {
  var packageName by rememberSaveable { mutableStateOf(initialPackageName) }
  val isValid = packageName.isNotBlank() && PACKAGE_NAME_REGEX.matches(packageName)
  val showError = packageName.isNotEmpty() && !isValid
  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = { Text(stringResource(R.string.install_external_package_dialog_title)) },
    text = {
      Column(verticalArrangement = spacedBy(8.dp)) {
        Text(stringResource(R.string.install_external_package_dialog_text))
        OutlinedTextField(
          value = packageName,
          onValueChange = { packageName = it.trim() },
          isError = showError,
          singleLine = true,
          label = { Text(stringResource(R.string.install_external_package_title)) },
          placeholder = { Text(stringResource(R.string.install_external_package_hint)) },
        )
        if (showError) {
          Text(
            text = stringResource(R.string.install_external_package_invalid),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(packageName) }, enabled = isValid) {
        Text(stringResource(R.string.ok))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismissRequest) { Text(stringResource(R.string.cancel)) }
    },
  )
}

@Preview
@Composable
private fun InstallerPackageDialogPreview() {
  FDroidContent { InstallerPackageDialog("com.example.installer", {}, {}) }
}
