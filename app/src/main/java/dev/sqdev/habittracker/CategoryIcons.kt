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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A category's icon is stored as a String name, like "Code" or "LunchDining".
 * Add more icons by adding a line to a section below.
 * If a line shows red, that icon isn't in your icons library version: just delete that line.
 */
private val ICON_SECTIONS: List<Pair<String, List<Pair<String, ImageVector>>>> = listOf(
    "Chores and home" to listOf(
        "CleaningServices" to Icons.Default.CleaningServices,
        "LocalLaundryService" to Icons.Default.LocalLaundryService,
        "Delete" to Icons.Default.Delete,
        "Kitchen" to Icons.Default.Kitchen,
        "Home" to Icons.Default.Home,
        "Chair" to Icons.Default.Chair,
        "Bed" to Icons.Default.Bed,
        "Bathtub" to Icons.Default.Bathtub,
        "Yard" to Icons.Default.Yard,
        "Build" to Icons.Default.Build,
        "Plumbing" to Icons.Default.Plumbing,
        "Hardware" to Icons.Default.Hardware,
        "ShoppingCart" to Icons.Default.ShoppingCart,
        "LocalGroceryStore" to Icons.Default.LocalGroceryStore,
        "Checkroom" to Icons.Default.Checkroom
    ),
    "Health and fitness" to listOf(
        "FitnessCenter" to Icons.Default.FitnessCenter,
        "DirectionsWalk" to Icons.Default.DirectionsWalk,
        "DirectionsRun" to Icons.Default.DirectionsRun,
        "DirectionsBike" to Icons.Default.DirectionsBike,
        "SelfImprovement" to Icons.Default.SelfImprovement,
        "Pool" to Icons.Default.Pool,
        "Hiking" to Icons.Default.Hiking,
        "SportsTennis" to Icons.Default.SportsTennis,
        "SportsBasketball" to Icons.Default.SportsBasketball,
        "SportsSoccer" to Icons.Default.SportsSoccer,
        "SportsVolleyball" to Icons.Default.SportsVolleyball,
        "SportsMartialArts" to Icons.Default.SportsMartialArts,
        "Surfing" to Icons.Default.Surfing,
        "Kayaking" to Icons.Default.Kayaking,
        "IceSkating" to Icons.Default.IceSkating,
        "Skateboarding" to Icons.Default.Skateboarding,
        "Rowing" to Icons.Default.Rowing,
        "Spa" to Icons.Default.Spa,
        "Bedtime" to Icons.Default.Bedtime,
        "Medication" to Icons.Default.Medication
    ),
    "Study and work" to listOf(
        "Code" to Icons.Default.Code,
        "MenuBook" to Icons.Default.MenuBook,
        "School" to Icons.Default.School,
        "Edit" to Icons.Default.Edit,
        "Work" to Icons.Default.Work,
        "LaptopMac" to Icons.Default.LaptopMac,
        "Science" to Icons.Default.Science,
        "Translate" to Icons.Default.Translate,
        "Calculate" to Icons.Default.Calculate,
        "Description" to Icons.Default.Description,
        "Assignment" to Icons.Default.Assignment,
        "Keyboard" to Icons.Default.Keyboard,
        "Mail" to Icons.Default.Mail,
        "Event" to Icons.Default.Event,
        "Schedule" to Icons.Default.Schedule,
        "Groups" to Icons.Default.Groups,
        "Psychology" to Icons.Default.Psychology
    ),
    "Hobbies and fun" to listOf(
        "Brush" to Icons.Default.Brush,
        "Palette" to Icons.Default.Palette,
        "Create" to Icons.Default.Create,
        "MusicNote" to Icons.Default.MusicNote,
        "Piano" to Icons.Default.Piano,
        "Mic" to Icons.Default.Mic,
        "Headphones" to Icons.Default.Headphones,
        "CameraAlt" to Icons.Default.CameraAlt,
        "Videocam" to Icons.Default.Videocam,
        "SportsEsports" to Icons.Default.SportsEsports,
        "Movie" to Icons.Default.Movie,
        "Theaters" to Icons.Default.Theaters,
        "Extension" to Icons.Default.Extension,
        "Casino" to Icons.Default.Casino,
        "Podcasts" to Icons.Default.Podcasts
    ),
    "Food and drink" to listOf(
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
        "SoupKitchen" to Icons.Default.SoupKitchen,
        "EmojiFoodBeverage" to Icons.Default.EmojiFoodBeverage,
        "WaterDrop" to Icons.Default.WaterDrop,
        "Cake" to Icons.Default.Cake,
        "LocalBar" to Icons.Default.LocalBar,
        "WineBar" to Icons.Default.WineBar,
        "OutdoorGrill" to Icons.Default.OutdoorGrill
    ),
    "Outdoors and travel" to listOf(
        "Flight" to Icons.Default.Flight,
        "DirectionsCar" to Icons.Default.DirectionsCar,
        "DirectionsBus" to Icons.Default.DirectionsBus,
        "TwoWheeler" to Icons.Default.TwoWheeler,
        "Train" to Icons.Default.Train,
        "Sailing" to Icons.Default.Sailing,
        "BeachAccess" to Icons.Default.BeachAccess,
        "Waves" to Icons.Default.Waves,
        "Anchor" to Icons.Default.Anchor,
        "Terrain" to Icons.Default.Terrain,
        "Landscape" to Icons.Default.Landscape,
        "Park" to Icons.Default.Park,
        "Forest" to Icons.Default.Forest,
        "WbSunny" to Icons.Default.WbSunny,
        "Cloud" to Icons.Default.Cloud,
        "Umbrella" to Icons.Default.Umbrella,
        "Public" to Icons.Default.Public
    ),
    "Pets and nature" to listOf(
        "Pets" to Icons.Default.Pets,
        "Eco" to Icons.Default.Eco,
        "LocalFlorist" to Icons.Default.LocalFlorist,
        "Grass" to Icons.Default.Grass
    ),
    "General" to listOf(
        "Star" to Icons.Default.Star,
        "Favorite" to Icons.Default.Favorite,
        "Celebration" to Icons.Default.Celebration,
        "Lightbulb" to Icons.Default.Lightbulb,
        "Mood" to Icons.Default.Mood,
        "EmojiEvents" to Icons.Default.EmojiEvents,
        "CardGiftcard" to Icons.Default.CardGiftcard,
        "Handshake" to Icons.Default.Handshake,
        "VolunteerActivism" to Icons.Default.VolunteerActivism,
        "Diamond" to Icons.Default.Diamond,
        "Savings" to Icons.Default.Savings,
        "Payments" to Icons.Default.Payments,
        "Flag" to Icons.Default.Flag,
        "Bookmark" to Icons.Default.Bookmark,
        "Alarm" to Icons.Default.Alarm,
        "Timer" to Icons.Default.Timer,
        "Notifications" to Icons.Default.Notifications,
        "Category" to Icons.Default.Category
    )
)

val CATEGORY_ICONS: Map<String, ImageVector> =
    ICON_SECTIONS.flatMap { (_, icons) -> icons }.toMap()

/** Section name to icon names, in the order the picker shows them. */
val MATERIAL_ICON_SECTIONS: List<Pair<String, List<String>>> =
    ICON_SECTIONS.map { (title, icons) -> title to icons.map { it.first } }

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
        // Categories saved with an emoji in the past still show up until you pick a new icon for them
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