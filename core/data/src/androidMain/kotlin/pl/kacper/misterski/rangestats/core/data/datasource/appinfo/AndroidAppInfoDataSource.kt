package pl.kacper.misterski.rangestats.core.data.datasource.appinfo

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat

internal class AndroidAppInfoDataSource(
    private val context: Context,
) : AppInfoDataSource {
    override fun getVersionLabel(): String {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
        return "${packageInfo.versionName} ($versionCode)"
    }
}
