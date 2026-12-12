package dev.sqdev.habittracker

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A category's icon is still just a String in the database.
 * If the string is one of the names below it draws a Material icon;
 * otherwise it's treated as an emoji, so your old categories keep working.
 * If any line below shows red, that icon isn't in your icons library version: just delete the line.
 */
val CATEGORY_ICONS: Map<String, ImageVector> = mapOf(
    // Productivity
    "Code" to Icons.Default.Code,
    "MenuBook" to Icons.Default.MenuBook,
    "School" to Icons.Default.School,
    "FitnessCenter" to Icons.Default.FitnessCenter,
    "DirectionsWalk" to Icons.Default.DirectionsWalk,
    "DirectionsRun" to Icons.Default.DirectionsRun,
    "DirectionsBike" to Icons.Default.DirectionsBike,
    "SelfImprovement" to Icons.Default.SelfImprovement,
    "Edit" to Icons.Default.Edit,
    "Brush" to Icons.Default.Brush,
    "Palette" to Icons.Default.Palette,
    "MusicNote" to Icons.Default.MusicNote,
    "SportsEsports" to Icons.Default.SportsEsports,
    "Work" to Icons.Default.Work,
    "LaptopMac" to Icons.Default.LaptopMac,
    "Science" to Icons.Default.Science,
    "Translate" to Icons.Default.Translate,
    "Bedtime" to Icons.Default.Bedtime,
    // Food
    "FreeBreakfast" to Icons.Default.FreeBreakfast,
    "LunchDining" to Icons.Default.LunchDining,
    "DinnerDining" to Icons.Default.DinnerDining,
    "Restaurant" to Icons.Default.Restaurant,
    "Cookie" to Icons.Default.Cookie,
    "LocalCafe" to Icons.Default.LocalCafe,
    "BakeryDining" to Icons.Default.BakeryDining,
    "RamenDining" to Icons.Default.RamenDining,
    "Icecream" to Icons.Default.Icecream,
    "LocalPizza" to Icons.Default.LocalPizza,
    "Fastfood" to Icons.Default.Fastfood,
    "SetMeal" to Icons.Default.SetMeal,
    "EggAlt" to Icons.Default.EggAlt,
    "RiceBowl" to Icons.Default.RiceBowl,
    "WaterDrop" to Icons.Default.WaterDrop,
    "EmojiFoodBeverage" to Icons.Default.EmojiFoodBeverage,
    "Kitchen" to Icons.Default.Kitchen,
    "SoupKitchen" to Icons.Default.SoupKitchen,
    // General
    "Home" to Icons.Default.Home,
    "Favorite" to Icons.Default.Favorite,
    "Pets" to Icons.Default.Pets,
    "WbSunny" to Icons.Default.WbSunny,
    "ShoppingCart" to Icons.Default.ShoppingCart,
    "Savings" to Icons.Default.Savings,
    "Payments" to Icons.Default.Payments,
    "Flight" to Icons.Default.Flight,
    "Spa" to Icons.Default.Spa,
    "Star" to Icons.Default.Star,
    "Celebration" to Icons.Default.Celebration,
    "Lightbulb" to Icons.Default.Lightbulb,
    "Category" to Icons.Default.Category,
    // Chores
    "CleaningServices" to Icons.Default.CleaningServices,
    "LocalLaundryService" to Icons.Default.LocalLaundryService,
    "Delete" to Icons.Default.Delete,
    "Notifications" to Icons.Default.Notifications
)

val MATERIAL_ICON_SECTIONS: List<Pair<String, List<String>>> = listOf(
    "Productivity" to listOf(
        "Code", "MenuBook", "School", "FitnessCenter", "DirectionsWalk", "DirectionsRun",
        "DirectionsBike", "SelfImprovement", "Edit", "Brush", "Palette", "MusicNote",
        "SportsEsports", "Work", "LaptopMac", "Science", "Translate", "Bedtime"
    ),
    "Food" to listOf(
        "FreeBreakfast", "LunchDining", "DinnerDining", "Restaurant", "Cookie", "LocalCafe",
        "BakeryDining", "RamenDining", "Icecream", "LocalPizza", "Fastfood", "SetMeal",
        "EggAlt", "RiceBowl", "WaterDrop", "EmojiFoodBeverage", "Kitchen", "SoupKitchen"
    ),
    "Chores" to listOf(
        "CleaningServices", "LocalLaundryService", "Delete", "Restaurant", "Kitchen", "Pets", "Home"
    ),
    "General" to listOf(
        "Home", "Favorite", "Pets", "WbSunny", "ShoppingCart", "Savings",
        "Payments", "Flight", "Spa", "Star", "Celebration", "Lightbulb"
    )
)

@Composable
fun CategoryIcon(
    icon: String,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = 24.dp
) {
    val vector = CATEGORY_ICONS[icon]
    if (vector != null) {
        Icon(vector, contentDescription = null, tint = tint, modifier = modifier.size(size))
    } else {
        Text(
            text = icon,
            fontSize = (size.value * 0.8f).sp,
            style = LocalTextStyle.current.copy(
                fontFamily = FontFamily.Default,
                lineHeight = TextUnit.Unspecified
            ),
            modifier = modifier
        )
    }
}