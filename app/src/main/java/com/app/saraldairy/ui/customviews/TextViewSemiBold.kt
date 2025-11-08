package com.app.saraldairy.ui.customviews

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.app.saraldairy.R

class TextViewSemiBold @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    init {

        init()

    }

    private fun init(){
        val typeface = Typeface.createFromAsset(context.assets,context.getString(R.string.font_SemiBold))
        setTypeface(typeface)
    }

}