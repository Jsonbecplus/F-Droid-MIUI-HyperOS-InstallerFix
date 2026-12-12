package org.fdroid.install

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_INSTALL_PACKAGE
import android.content.Intent.ACTION_VIEW
import android.content.Intent.EXTRA_NOT_UNKNOWN_SOURCE
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
import android.os.Build.VERSION.SDK_INT
import androidx.annotation.WorkerThread
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.concurrent.TimeUnit.MINUTES
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import org.fdroid.R
import org.fdroid.settings.SettingsManager
import org.fdroid.ui.utils.isAppInForeground

/**
 * Installs downloaded APKs without using Android's [android.content.pm.PackageInstaller] sessions.
 *
 * There are two alternatives:
 * * [installExternally] hands the APK over to a user-configured installer app. This needs the app
 *   to be in the foreground, because Android restricts starting activities from the background.
 * * [installAsRoot] runs `pm install` through `su`. This works in the background, but needs root
 *   access and the user's consent for the root grant.
 *
 * Shizuku support can be added later by adding a value to
 * [org.fdroid.settings.SettingsConstants.InstallMethodValues], handling it in [AppInstallManager]
 * and running the same `pm install` command through Shizuku's privileged shell here.
 */
@Singleton
class AlternativeInstaller
@Inject
constructor(
  @param:ApplicationContext private val context: Context,
  private val settingsManager: SettingsManager,
) {

  companion object {
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    private const val ROOT_TIMEOUT_MINUTES = 2L
  }

  private val log = KotlinLogging.logger {}

  /**
   * Hands the APK at [apkFile] over to the installer app configured in the settings.
   *
   * We don't get a reliable result from the other app, so we return [InstallState.UserAborted]
   * after handing the APK over, which clears our in-progress state. The UI picks up the result once
   * the user comes back to the app.
   */
  @WorkerThread
  @SuppressLint("RequestInstallPackagesPolicy")
  @Suppress("DEPRECATION")
  fun installExternally(apkFile: File, state: InstallStateWithInfo): InstallState {
    val installerPackage = settingsManager.externalInstallerPackage
    if (installerPackage.isBlank()) {
      log.warn { "No external installer package configured" }
      return InstallState.Error(context.getString(R.string.install_external_no_package), state)
    }
    if (!context.isAppInForeground()) {
      log.warn { "Can't start external installer $installerPackage from the background" }
      return InstallState.Error(
        context.getString(R.string.install_external_needs_foreground),
        state,
      )
    }
    val uri =
      try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
      } catch (e: Exception) {
        log.error(e) { "Error getting content URI for ${apkFile.name}: " }
        return InstallState.Error(
          context.getString(R.string.install_external_error, e.message.orEmpty()),
          state,
        )
      }
    try {
      // the intent flag should be enough, but granting explicitly is more reliable
      context.grantUriPermission(installerPackage, uri, FLAG_GRANT_READ_URI_PERMISSION)
    } catch (e: SecurityException) {
      log.warn(e) { "Could not grant URI permission to $installerPackage: " }
    }
    val intent =
      Intent(ACTION_INSTALL_PACKAGE).apply {
        setDataAndType(uri, APK_MIME_TYPE)
        addFlags(FLAG_ACTIVITY_NEW_TASK or FLAG_GRANT_READ_URI_PERMISSION)
        putExtra(EXTRA_NOT_UNKNOWN_SOURCE, true)
        setPackage(installerPackage)
      }
    return try {
      context.startActivity(intent)
      log.info { "Handed ${apkFile.name} over to $installerPackage" }
      InstallState.UserAborted
    } catch (e: ActivityNotFoundException) {
      // some installer apps only listen for ACTION_VIEW, so try that before giving up
      log.warn { "$installerPackage doesn't handle $intent, trying $ACTION_VIEW instead" }
      try {
        context.startActivity(Intent(intent).setAction(ACTION_VIEW))
        InstallState.UserAborted
      } catch (e: ActivityNotFoundException) {
        log.error(e) { "$installerPackage can't install APKs: " }
        InstallState.Error(
          context.getString(R.string.install_external_not_found, installerPackage),
          state,
        )
      } catch (e: Exception) {
        log.error(e) { "Error starting external installer $installerPackage: " }
        InstallState.Error(
          context.getString(R.string.install_external_error, e.message.orEmpty()),
          state,
        )
      }
    } catch (e: Exception) {
      log.error(e) { "Error starting external installer $installerPackage: " }
      InstallState.Error(
        context.getString(R.string.install_external_error, e.message.orEmpty()),
        state,
      )
    }
  }

  /**
   * Installs the APK at [apkFile] by running `pm install` as root.
   *
   * The `-i` argument makes F-Droid the recorded installer, so that update ownership keeps working
   * for future updates. `--user` makes sure the app is installed for the user that is currently
   * running F-Droid (as root, `pm` would default to user 0 otherwise).
   */
  @WorkerThread
  suspend fun installAsRoot(apkFile: File, state: InstallStateWithInfo): InstallState =
    withContext(Dispatchers.IO) {
      // user id is the first digit of the uid, see android.os.Process.PER_USER_RANGE
      val userId = android.os.Process.myUid() / 100000
      val command =
        "pm install -r -i ${context.packageName.shellQuote()} --user $userId " +
          apkFile.absolutePath.shellQuote()
      log.info { "Installing ${apkFile.name} as root: $command" }
      val process =
        try {
          ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        } catch (e: Exception) {
          log.error(e) { "Could not start su: " }
          return@withContext InstallState.Error(
            context.getString(R.string.install_root_unavailable),
            state,
          )
        }
      try {
        val finished =
          if (SDK_INT >= 26) {
            process.waitFor(ROOT_TIMEOUT_MINUTES, MINUTES)
          } else {
            process.waitFor()
            true
          }
        if (!finished) {
          log.error { "Root installation of ${apkFile.name} timed out" }
          process.destroy()
          return@withContext InstallState.Error(
            context.getString(R.string.install_root_timeout),
            state,
          )
        }
        val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
        val exitCode = process.exitValue()
        val succeeded =
          when {
            output.contains("Failure", ignoreCase = true) -> false
            output.contains("Success", ignoreCase = true) -> true
            else -> exitCode == 0
          }
        if (succeeded) {
          log.info { "Root installation of ${apkFile.name} succeeded" }
          InstallState.Installed(
            name = state.name,
            versionName = state.versionName,
            currentVersionName = state.currentVersionName,
            lastUpdated = state.lastUpdated,
            iconModel = state.iconModel,
          )
        } else {
          log.error { "pm install failed with exit code $exitCode: $output" }
          val msg = output.ifBlank { "pm install exited with code $exitCode" }
          InstallState.Error(context.getString(R.string.install_root_failed, msg), state)
        }
      } catch (e: Exception) {
        log.error(e) { "Error during root installation: " }
        InstallState.Error(
          context.getString(R.string.install_root_error, e.message.orEmpty()),
          state,
        )
      } finally {
        process.destroy()
      }
    }

  private fun String.shellQuote() = "'" + replace("'", "'\\''") + "'"
}
