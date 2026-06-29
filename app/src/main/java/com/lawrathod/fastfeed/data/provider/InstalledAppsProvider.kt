package com.lawrathod.fastfeed.data.provider

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.lawrathod.fastfeed.data.model.FeedApp
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class InstalledAppsProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val packageManager: PackageManager = context.packageManager
) {
    suspend fun getInstalledApps(): List<FeedApp> = withContext(Dispatchers.IO) {
        packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .map {
                FeedApp(
                    packageName = it.packageName,
                    label = packageManager.getApplicationLabel(it).toString(),
                    budgetSeconds = 0,
                    order = 0
                )
            }
            .sortedBy { it.label }
    }
}
