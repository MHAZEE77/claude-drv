package com.silkysys.driver.app.utility

import android.content.Context
import android.content.res.Configuration
import java.util.*

object LocaleManager {

    val SELECTED_LANGUAGE = "MEW_CURRENT_-- USER_LANGUAGE"

    var englishFlag = "en"
    var arabicFlag = "ar"
    var urduFlag = "ur"
    var hindiFlag = "hi"
    val arrayLanguage = arrayOf("English", "العربية", "اردو", "भारतीय")
    val arrayFlag = arrayOf(englishFlag, arabicFlag, urduFlag, hindiFlag)

    fun setLocale(context: Context?): Context {
        return updateResources(context!!, getCurrentLanguage(context)!!)
    }

    fun setNewLocale(context: Context, language: String) {

        persistLanguagePreference(context, language)
        updateResources(context, language)
    }

    fun getCurrentLanguage(context: Context?): String? {

        return context?.let { SavePref(it).language }
    }

    fun persistLanguagePreference(context: Context, language: String) {

        SavePref(context).language = language
    }

    fun updateResources(context: Context, language: String): Context {

        var contextFun = context

        var locale = Locale(language)
        Locale.setDefault(locale)

        var resources = context.resources
        var configuration = Configuration(resources.configuration)

        configuration.setLocale(locale)
        contextFun = context.createConfigurationContext(configuration)
        return contextFun
    }

    fun getLocaleIndex(language: String) : Int? {
        return arrayFlag.indexOfFirst { it.equals(language, true) }
    }
}