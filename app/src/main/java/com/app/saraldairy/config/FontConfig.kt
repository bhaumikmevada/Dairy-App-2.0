package com.app.saraldairy.config

import android.content.Context
import android.graphics.Typeface
import java.lang.Character.UnicodeScript

class FontConfig {

     companion object{

         fun detectScript(text : String) : UnicodeScript?{
             if (text.isEmpty()) return null
             for (char in text){
                 val script = Character.UnicodeScript.of(char.code)
                 if (script != UnicodeScript.COMMON && script != UnicodeScript.INHERITED) {
                     return script
                 }
             }
             return UnicodeScript.LATIN
         }

         data class FontConfigs(val fontPath: String, val supportedScripts: Set<UnicodeScript>)

         val fontMap = listOf(
             FontConfigs("fonts/noto_sans_regular.ttf", setOf(UnicodeScript.LATIN, UnicodeScript.COMMON)),
             FontConfigs("fonts/NotoSansDevanagari-Regular.ttf", setOf(UnicodeScript.DEVANAGARI)),
         )

         private val typefaceCache = mutableMapOf<String,Typeface>()

         fun getFontForScript(script: UnicodeScript?, context: Context) : Typeface{
             val fontConfig = fontMap.find { script in it.supportedScripts } ?: fontMap.first()
             return typefaceCache.getOrPut(fontConfig.fontPath) {
                 Typeface.createFromAsset(context.assets, fontConfig.fontPath)
             }
         }

     }
 }