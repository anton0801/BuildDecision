package com.buildingdecc.BuildDecisions.domain.usecases

import android.util.Log
import com.buildingdecc.BuildDecisions.MainApplication
import com.buildingdecc.BuildDecisions.domain.data.BatchManagerRepImpl
import com.buildingdecc.BuildDecisions.domain.data.BatchingNotificationsPushTokenUseCase
import com.buildingdecc.BuildDecisions.domain.data.BatchingSystemSerI
import com.buildingdecc.BuildDecisions.domain.model.BatchManagerEntity
import com.buildingdecc.BuildDecisions.domain.model.BatchManagerMainParam

class BatchManagerAllUseCaseInApplication(
    private val batchManagerRepImpl: BatchManagerRepImpl,
    private val batchingSystemSerI: BatchingSystemSerI,
    private val batchingNotificationsPushTokenUseCase: BatchingNotificationsPushTokenUseCase,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?): BatchManagerEntity? {
        val params = BatchManagerMainParam(
            feedMixLocale = batchingSystemSerI.getLocaleOfUserFeedMix(),
            feedMixPushToken = batchingNotificationsPushTokenUseCase.batchManagerGetToken(),
            feedMixAfId = batchingSystemSerI.getAppsflyerIdForApp()
        )
        Log.d(MainApplication.MAIN_TAG, "Params for request: $params")
        return batchManagerRepImpl.batchManagerAppObtainClient(params, conversion)
    }


}