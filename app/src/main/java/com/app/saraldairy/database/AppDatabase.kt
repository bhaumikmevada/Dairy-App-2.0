package com.app.saraldairy.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.app.saraldairy.database.dao.MenuRightsDao
import com.app.saraldairy.database.dao.collection_daos.RateDetailsDao
import com.app.saraldairy.database.dao.collection_daos.RateHeadersDao
import com.app.saraldairy.database.dao.collection_daos.RateMappingDao
import com.app.saraldairy.database.dao.collection_daos.RateTypesDao
import com.app.saraldairy.database.dao.master.CollectionMasterDao
import com.app.saraldairy.database.dao.download_setting.DownloadCollectionSettingDao
import com.app.saraldairy.database.dao.download_setting.DownloadInvoicePrintSettingDao
import com.app.saraldairy.database.dao.download_setting.DownloadMachineSettingDao
import com.app.saraldairy.database.dao.download_setting.DownloadMilkSaleSettingDao
import com.app.saraldairy.database.dao.download_setting.DownloadPaymentRegisterSettingsDao
import com.app.saraldairy.database.dao.download_setting.DownloadPropertiesDao
import com.app.saraldairy.database.dao.download_setting.DownloadSettingsDao
import com.app.saraldairy.database.dao.master.FarmerMasterDao
import com.app.saraldairy.database.dao.settings.CollectionSettingDao
import com.app.saraldairy.database.dao.settings.InvoicePrintSettingDao
import com.app.saraldairy.database.dao.settings.MachineSettingDao
import com.app.saraldairy.database.dao.settings.MilkSaleBillPrintSettingDao
import com.app.saraldairy.database.dao.settings.PaymentRegisterSettingsDao
import com.app.saraldairy.database.dao.settings.SettingsDao
import com.app.saraldairy.database.entities.MenuRightEntity
import com.app.saraldairy.database.entities.collection_entities.RateDetailsEntity
import com.app.saraldairy.database.entities.collection_entities.RateHeadersEntity
import com.app.saraldairy.database.entities.collection_entities.RateMappingEntity
import com.app.saraldairy.database.entities.collection_entities.RateTypesEntity
import com.app.saraldairy.database.entities.master.CollectionMasterEntity
import com.app.saraldairy.database.entities.download_settings.DownloadCollectionSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadInvoicePrintSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadMachineSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadMilkSaleSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadPaymentRegisterSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadPropertiesSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadSettingsEntity
import com.app.saraldairy.database.entities.master.FarmerMasterEntity
import com.app.saraldairy.database.entities.settings.CollectionSettingEntity
import com.app.saraldairy.database.entities.settings.InvoicePrintSettingEntity
import com.app.saraldairy.database.entities.settings.MachineSettingsEntity
import com.app.saraldairy.database.entities.settings.MilkSaleBillPrintSettingEntity
import com.app.saraldairy.database.entities.settings.PaymentRegisterSettingEntity
import com.app.saraldairy.database.entities.settings.SettingsEntity

@Database(entities = [RateDetailsEntity::class,RateHeadersEntity::class,RateMappingEntity::class,
                     RateTypesEntity::class,SettingsEntity::class,PaymentRegisterSettingEntity::class,
                     InvoicePrintSettingEntity::class,MilkSaleBillPrintSettingEntity::class,
                     CollectionSettingEntity::class,MachineSettingsEntity::class,
                     DownloadPropertiesSettingEntity::class,DownloadSettingsEntity::class,
                     DownloadPaymentRegisterSettingEntity::class,DownloadInvoicePrintSettingEntity::class,
                     DownloadMilkSaleSettingEntity::class,DownloadCollectionSettingEntity::class,
                     DownloadMachineSettingEntity::class,
                     MenuRightEntity::class,
                     CollectionMasterEntity::class,
                     FarmerMasterEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase(){

    abstract fun rateDetailsDao(): RateDetailsDao
    abstract fun rateHeadersDao(): RateHeadersDao
    abstract fun rateMappingDao(): RateMappingDao
    abstract fun rateTypesDao(): RateTypesDao
    abstract fun settingsDao() : SettingsDao
    abstract fun paymentRegisterSettingDao() : PaymentRegisterSettingsDao
    abstract fun invoicePrintSettingDao() : InvoicePrintSettingDao
    abstract fun milkSaleBillPrintSettingDao() : MilkSaleBillPrintSettingDao
    abstract fun collectionSettingDao() : CollectionSettingDao
    abstract fun machineSettingDao() : MachineSettingDao
    abstract fun downloadPropertiesDao() : DownloadPropertiesDao
    abstract fun downloadSettingsDao() : DownloadSettingsDao
    abstract fun downloadPaymentRegisterSettingDao() : DownloadPaymentRegisterSettingsDao
    abstract fun downloadInvoicePrintSettingDao() : DownloadInvoicePrintSettingDao
    abstract fun downloadMilkSaleSettingDao() : DownloadMilkSaleSettingDao
    abstract fun downloadCollectionSettingDao() : DownloadCollectionSettingDao
    abstract fun downloadMachineSettingDao() : DownloadMachineSettingDao
    abstract fun menuRightDao() : MenuRightsDao
    abstract fun collectionMasterDao() : CollectionMasterDao
    abstract fun farmerMasterDao() : FarmerMasterDao
}