package com.app.saraldairy.ui.activities.rate_chart.model

data class TableRowModel (
    val FAT : Double,
    val SNF : Double,
    val LR : Double,
    var Rate : Double,
    var originalRate: Double = Rate
)