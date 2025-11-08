package com.app.saraldairy.ui.customviews

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.CustomEdittextBinding

@SuppressLint("Recycle", "CustomViewStyleable")
class CustomEditText @JvmOverloads constructor(context: Context,
                                               attrs: AttributeSet?, defStyleAttr: Int = 0) :
    ConstraintLayout(context,attrs,defStyleAttr) {

        private lateinit var binding: CustomEdittextBinding

    init {
        val view = inflate(context, R.layout.custom_edittext, this)
        binding = CustomEdittextBinding.bind(view)


        binding.textInputEditText.isCursorVisible = true

        attrs?.let {

            val styledAttributes = context.obtainStyledAttributes(it, R.styleable.CustomEditTextStylable, 0, 0)
            val hint = styledAttributes.getString(R.styleable.CustomEditTextStylable_hintText)
            val maxLength = styledAttributes.getInt(R.styleable.CustomEditTextStylable_maxLength, -1)
            val fontSize = styledAttributes.getDimension(R.styleable.CustomEditTextStylable_fontSize, 14f)
            val fontFamily = styledAttributes.getString(R.styleable.CustomEditTextStylable_fontFamily)
            val isSingleLine = styledAttributes.getBoolean(R.styleable.CustomEditTextStylable_isSingleLine, true)
            val inputType = styledAttributes.getInt(R.styleable.CustomEditTextStylable_inputType, 0)
            val textColor = styledAttributes.getColor(R.styleable.CustomEditTextStylable_textColor, ResourcesCompat.getColor(resources, android.R.color.black, null))
            val hintColor = styledAttributes.getColor(R.styleable.CustomEditTextStylable_hintColor,-1)

            binding.textInputLayout.hint = hint
            try {
                when (inputType) {
                    0 -> binding.textInputEditText.inputType = InputType.TYPE_CLASS_TEXT // Default: text
                    1 -> binding.textInputEditText.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    2 -> binding.textInputEditText.inputType = InputType.TYPE_CLASS_PHONE
                    3 -> binding.textInputEditText.inputType = InputType.TYPE_CLASS_NUMBER
                    4 -> binding.textInputEditText.inputType = InputType.TYPE_TEXT_VARIATION_PASSWORD
                }

                if (maxLength > 0) {
                    binding.textInputEditText.filters = arrayOf(android.text.InputFilter.LengthFilter(maxLength))
                }


                binding.textInputEditText.setTextColor(textColor)


                if (maxLength > 0) {
                    binding.textInputEditText.filters = arrayOf(InputFilter.LengthFilter(maxLength))
                }

                if(hintColor != -1){
                    binding.textInputLayout.defaultHintTextColor = ColorStateList.valueOf(hintColor)
                }

                binding.textInputEditText.setTextColor(textColor)

                binding.textInputEditText.textSize = fontSize
                fontFamily?.let {
                    val typeface = ResourcesCompat.getFont(context, getFontResId(it))
                    if (typeface != null) {
                        binding.textInputEditText.typeface = typeface
                    }
                }

                binding.textInputEditText.isSingleLine = isSingleLine
                if (!isSingleLine) {
                    binding.textInputEditText.imeOptions = EditorInfo.IME_FLAG_NO_ENTER_ACTION
                }

            } finally {
                styledAttributes.recycle()
            }

            binding.textInputEditText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                   showKeyboard()
                }
            }
            binding.textInputEditText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    updateHeight(s)
                }

                override fun afterTextChanged(s: Editable?) {}
            })

            binding.textInputEditText.post {
                binding.textInputEditText.requestFocus()
                binding.textInputEditText.isCursorVisible = true
                showKeyboard()
            }


        }
    }

    private fun getFontResId(fontFamilyName: String): Int {
        return when (fontFamilyName.lowercase()) {
            "poppins" -> R.font.poppins_regular
            else -> R.font.poppins_regular
        }
    }

    private fun showKeyboard(){
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.textInputEditText, InputMethodManager.SHOW_IMPLICIT)
    }
    private fun updateHeight(s: CharSequence?) {
        val lines = s?.split("\n")?.size ?: 1
        val newHeight = (56 + (lines - 1) * 24).coerceAtLeast(56) // Base height + per line
        binding.textInputEditText.layoutParams.height = newHeight.dpToPx(context)
        binding.textInputEditText.requestLayout()
        binding.textInputEditText.invalidate()
    }

    private fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

    fun getText(): String {
        return binding.textInputEditText.text.toString()
    }

    fun setText(text: String) {
        binding.textInputEditText.setText(text)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (!binding.textInputEditText.hasFocus()) {
            binding.textInputEditText.requestFocus()
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.textInputEditText, InputMethodManager.SHOW_IMPLICIT)
        }
    }
}