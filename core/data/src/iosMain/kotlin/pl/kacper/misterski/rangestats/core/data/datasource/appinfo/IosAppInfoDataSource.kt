package pl.kacper.misterski.rangestats.core.data.datasource.appinfo

import platform.Foundation.NSBundle

internal class IosAppInfoDataSource : AppInfoDataSource {
    override fun getVersionLabel(): String {
        val info = NSBundle.mainBundle.infoDictionary
        val shortVersion = info?.get("CFBundleShortVersionString") as? String ?: ""
        val buildVersion = info?.get("CFBundleVersion") as? String ?: ""
        return "$shortVersion ($buildVersion)"
    }
}
