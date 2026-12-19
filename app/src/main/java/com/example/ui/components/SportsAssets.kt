package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

@DrawableRes
fun sportCategoryDrawable(sport: String): Int = when (sport.lowercase()) {
    "cricket" -> R.drawable.img_cat_cricket
    "football", "soccer" -> R.drawable.img_cat_football
    "basketball" -> R.drawable.img_cat_basketball
    "tennis" -> R.drawable.img_cat_tennis
    "baseball" -> R.drawable.img_cat_baseball
    "kabaddi" -> R.drawable.img_cat_kabaddi
    "handball" -> R.drawable.img_cat_football
    else -> R.drawable.img_featured_clash
}
