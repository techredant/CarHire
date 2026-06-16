package com.carhire.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.carhire.app.ui.navigation.BottomNavItem

data class NavBarIcon(val selected: ImageVector, val unselected: ImageVector)

private val navIcons = mapOf(
    BottomNavItem.HOME to NavBarIcon(Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem.BOOKINGS to NavBarIcon(Icons.Filled.Receipt, Icons.Outlined.Receipt),
    BottomNavItem.FAVORITES to NavBarIcon(Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavItem.PROFILE to NavBarIcon(Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun CarHireBottomBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    notificationBadge: Int = 0,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        BottomNavItem.entries.forEach { item ->
            val selected = selectedRoute == item.route ||
                (item == BottomNavItem.HOME && selectedRoute.startsWith("home"))
            val icons = navIcons[item]!!

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    if (item == BottomNavItem.PROFILE && notificationBadge > 0) {
                        BadgedBox(badge = { Badge { Text("$notificationBadge") } }) {
                            Icon(
                                imageVector = if (selected) icons.selected else icons.unselected,
                                contentDescription = item.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) icons.selected else icons.unselected,
                            contentDescription = item.label
                        )
                    }
                },
                label = { Text(item.label) }
            )
        }
    }
}

@Composable
fun CarHireTopBarTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}
