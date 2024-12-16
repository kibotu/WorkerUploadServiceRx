package com.exozet.uploader

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters


class WifiConnectWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result = Result.success()
}