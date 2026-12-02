package com.periodicexplorer.ads

import com.periodicexplorer.ads.child_safety.AgeGroup
import com.periodicexplorer.ads.child_safety.AgeProvider
import com.periodicexplorer.ads.config.AdsConfig
import com.periodicexplorer.ads.consent.ConsentManager
import com.periodicexplorer.ads.consent.UmpConsentManager
import com.periodicexplorer.ads.manager.AndroidConnectivityMonitor
import com.periodicexplorer.ads.manager.ConnectivityMonitor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdsConfigModule {
    @Provides
    @Singleton
    fun provideAdsConfig(): AdsConfig = AdsConfig.fromBuild()

    /** O app não pergunta a idade: todos recebem o tratamento de idade desconhecida (= infantil). */
    @Provides
    fun provideAgeProvider(): AgeProvider = AgeProvider { AgeGroup.UNKNOWN }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AdsBindingsModule {
    @Binds
    abstract fun bindConsentManager(impl: UmpConsentManager): ConsentManager

    @Binds
    abstract fun bindConnectivityMonitor(impl: AndroidConnectivityMonitor): ConnectivityMonitor
}
