package com.kevin.shelflife.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.kevin.shelflife.data.local.ShelfLifeDatabase
import com.kevin.shelflife.data.repository.PantryRepository
import java.util.concurrent.TimeUnit

class ExpiryCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = ShelfLifeDatabase.getDatabase(applicationContext)
        val repo = PantryRepository(
            db.pantryItemDao(),
            db.shoppingListDao(),
            db.wasteLogDao(),
            applicationContext
        )

        // Mark items as expired
        repo.markExpiredItems()

        // Get items expiring in 3 days
        val expiringItems = repo.getItemsExpiringSoon()
        val urgentItems = expiringItems.filter { it.daysUntilExpiry() <= 1 }

        if (urgentItems.isNotEmpty()) {
            NotificationHelper.showExpiryNotification(applicationContext, urgentItems)
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "expiry_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(12, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
