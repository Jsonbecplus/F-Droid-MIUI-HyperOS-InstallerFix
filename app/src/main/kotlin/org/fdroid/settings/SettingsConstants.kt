package org.fdroid.settings

import androidx.annotation.StringRes
import org.fdroid.R
import org.fdroid.database.AppListSortOrder
import org.fdroid.settings.SettingsConstants.AppUpdateValues
import org.fdroid.settings.SettingsConstants.InstallMethodValues
import org.fdroid.settings.SettingsConstants.MirrorChooserValues
import org.fdroid.settings.SettingsConstants.RepoUpdateValues

object SettingsConstants {

  const val PREF_KEY_LAST_UPDATE_CHECK = "lastUpdateCheck"
  const val PREF_DEFAULT_LAST_UPDATE_CHECK = -1L

  const val PREF_KEY_THEME = "theme"
  const val PREF_DEFAULT_THEME = "followSystem"

  const val PREF_KEY_DYNAMIC_COLORS = "dynamicColors"
  const val PREF_DEFAULT_DYNAMIC_COLORS = false

  enum class RepoUpdateValues(val workerEnabled: Boolean) {
    OnlyWifi(true),
    Always(true),
    OnlyWhenOpenApp(false),
    Never(false),
  }

  enum class AppUpdateValues(val workerEnabled: Boolean) {
    Immediately(false),
    OnlyWifi(true),
    Always(true),
    Never(false),
  }

  /**
   * How downloaded APKs are installed.
   *
   * Note that [External] and [Root] bypass the [android.content.pm.PackageInstaller] session API
   * that [Session] uses. A future `Shizuku` value can be added here and handled in
   * `org.fdroid.install.AppInstallManager` by running `pm install` through Shizuku.
   */
  enum class InstallMethodValues {
    /** Use Android's built-in [android.content.pm.PackageInstaller] (pre-approval and sessions). */
    Session,

    /**
     * Hand the APK over to the installer app configured in [PREF_KEY_EXTERNAL_INSTALLER_PACKAGE].
     */
    External,

    /** Run `pm install` as root via `su`. */
    Root,
  }

  const val PREF_KEY_REPO_AUTO_UPDATES = "repoAutoUpdates"
  val PREF_DEFAULT_REPO_AUTO_UPDATES = RepoUpdateValues.OnlyWifi.name

  const val PREF_KEY_APP_AUTO_UPDATES = "appAutoUpdates"
  val PREF_DEFAULT_APP_AUTO_UPDATES = AppUpdateValues.OnlyWifi.name

  enum class MirrorChooserValues {
    Random {
      override val res = R.string.pref_mirror_chooser_summary_random
    },
    PreferForeign {
      override val res = R.string.pref_mirror_chooser_summary_prefer_foreign
    };

    @get:StringRes abstract val res: Int
  }

  const val PREF_KEY_MIRROR_CHOOSER = "mirrorChooser"
  val PREF_DEFAULT_MIRROR_CHOOSER = MirrorChooserValues.Random.name

  const val PREF_KEY_PROXY = "proxy"
  const val PREF_DEFAULT_PROXY = ""

  const val PREF_USE_DNS_CACHE = "useDnsCache"
  const val PREF_USE_DNS_CACHE_DEFAULT = false

  const val PREF_DNS_CACHE = "dnsCache"
  const val PREF_DNS_CACHE_DEFAULT = ""

  const val PREF_ERROR_CACHE = "errorCache"
  const val PREF_ERROR_CACHE_DEFAULT = ""

  const val PREF_KEY_PREVENT_SCREENSHOTS = "preventScreenshots"
  const val PREF_DEFAULT_PREVENT_SCREENSHOTS = false

  const val PREF_KEY_WARN_WHEN_METERED = "warnWhenMetered"
  const val PREF_DEFAULT_WARN_WHEN_METERED = true

  const val PREF_KEY_SHOW_SEARCH_KEYBOARD = "showSearchKeyboard"
  const val PREF_DEFAULT_SHOW_SEARCH_KEYBOARD = false

  const val PREF_KEY_SHOW_INCOMPATIBLE = "incompatibleVersions"
  const val PREF_DEFAULT_SHOW_INCOMPATIBLE = true

  const val PREF_KEY_APP_LIST_SORT_ORDER = "appListSortOrder"
  const val PREF_DEFAULT_APP_LIST_SORT_ORDER = "lastUpdated"

  const val PREF_KEY_PRIVILEGED_EXTENSION_NEEDS_MIGRATION = "privilegedExtensionNeedsMigration"
  const val PREF_DEFAULT_PRIVILEGED_EXTENSION_NEEDS_MIGRATION = true

  fun getAppListSortOrder(s: String?) =
    when (s) {
      "name" -> AppListSortOrder.NAME
      else -> AppListSortOrder.LAST_UPDATED
    }

  fun AppListSortOrder.toSettings() =
    when (this) {
      AppListSortOrder.LAST_UPDATED -> "lastUpdated"
      AppListSortOrder.NAME -> "name"
    }

  const val PREF_KEY_MY_APPS_SORT_ORDER = "myAppsSortOrder"
  const val PREF_DEFAULT_MY_APPS_SORT_ORDER = "name"

  const val PREF_KEY_IGNORED_APP_ISSUES = "ignoredAppIssues"

  const val PREF_KEY_INSTALL_HISTORY = "keepInstallHistory"
  const val PREF_DEFAULT_INSTALL_HISTORY = false

  const val PREF_KEY_INSTALL_METHOD = "installMethod"
  val PREF_DEFAULT_INSTALL_METHOD = InstallMethodValues.Session.name

  const val PREF_KEY_EXTERNAL_INSTALLER_PACKAGE = "externalInstallerPackage"
  const val PREF_DEFAULT_EXTERNAL_INSTALLER_PACKAGE = ""

  const val PREF_KEY_LAST_DB_REPAIR_CHECK = "lastDbRepairCheck"
  const val PREF_DEFAULT_LAST_DB_REPAIR_CHECK = -1L
}

fun String?.toRepoUpdateValue() =
  try {
    if (this == null) RepoUpdateValues.OnlyWifi else RepoUpdateValues.valueOf(this)
  } catch (_: IllegalArgumentException) {
    RepoUpdateValues.OnlyWifi
  }

fun String?.toAppUpdateValue() =
  try {
    if (this == null) AppUpdateValues.OnlyWifi else AppUpdateValues.valueOf(this)
  } catch (_: IllegalArgumentException) {
    AppUpdateValues.OnlyWifi
  }

fun String?.toMirrorChooserValue() =
  try {
    if (this == null) MirrorChooserValues.Random else MirrorChooserValues.valueOf(this)
  } catch (_: IllegalArgumentException) {
    MirrorChooserValues.Random
  }

fun String?.toInstallMethodValue() =
  try {
    if (this == null) InstallMethodValues.Session else InstallMethodValues.valueOf(this)
  } catch (_: IllegalArgumentException) {
    InstallMethodValues.Session
  }
