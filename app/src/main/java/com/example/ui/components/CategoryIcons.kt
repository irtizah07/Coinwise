package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.PaymentMethod
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CategoryIconMapper {
    val selectableIcons = listOf(
        "restaurant" to Icons.Rounded.Restaurant,
        "shopping" to Icons.Rounded.ShoppingBag,
        "car" to Icons.Rounded.DirectionsCar,
        "school" to Icons.Rounded.School,
        "movie" to Icons.Rounded.Movie,
        "receipt" to Icons.Rounded.ReceiptLong,
        "health" to Icons.Rounded.MedicalServices,
        "flight" to Icons.Rounded.Flight,
        "work" to Icons.Rounded.Work,
        "store" to Icons.Rounded.Storefront,
        "laptop" to Icons.Rounded.Laptop,
        "gift" to Icons.Rounded.CardGiftcard,
        "savings" to Icons.Rounded.Savings,
        "home" to Icons.Rounded.Home,
        "bolt" to Icons.Rounded.Bolt,
        "coffee" to Icons.Rounded.LocalCafe,
        "pets" to Icons.Rounded.Pets,
        "category" to Icons.Rounded.Category
    )

    fun iconFor(key: String): ImageVector =
        selectableIcons.firstOrNull { it.first == key }?.second ?: Icons.Rounded.Category

    fun iconForPayment(method: PaymentMethod): ImageVector = when (method) {
        PaymentMethod.CASH -> Icons.Rounded.Payments
        PaymentMethod.UPI -> Icons.Rounded.Bolt
        PaymentMethod.DEBIT_CARD -> Icons.Rounded.AccountBalanceWallet
        PaymentMethod.CREDIT_CARD -> Icons.Rounded.AttachMoney
        PaymentMethod.BANK_TRANSFER -> Icons.Rounded.AccountBalance
        PaymentMethod.OTHER -> Icons.Rounded.Category
    }
}

object DateUtils {
    private val shortDateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val headerDateFmt = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
    private val dateTimeFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val monthYearFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun formatShortDate(millis: Long): String = shortDateFmt.format(Date(millis))
    fun formatHeaderDate(millis: Long): String = headerDateFmt.format(Date(millis))
    fun formatDateTime(millis: Long): String = dateTimeFmt.format(Date(millis))
    fun formatMonthYear(millis: Long): String = monthYearFmt.format(Date(millis))
}
