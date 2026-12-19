package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ALL_SPORTS
import com.example.data.model.Prediction
import com.example.data.model.UserProfile
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.MaxCrimson
import com.example.ui.theme.MaxDarkBurgundy
import com.example.ui.theme.MaxGold
import com.example.ui.theme.MaxLightBg
import com.example.ui.theme.MaxPrimaryRed
import com.example.ui.theme.ScoreFontFamily

private val POPULAR_TEAMS = listOf(
    "IND" to 0xFF1565C0L,
    "AUS" to 0xFFD4A017L,
    "MCI" to 0xFF2196F3L,
    "LIV" to 0xFFD32F2FL,
    "RMA" to 0xFF512DA8L,
    "LAL" to 0xFF6A1B9AL,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    predictions: List<Prediction>,
    isAdmin: Boolean,
    unreadNotifs: Int,
    onSaveProfile: (String, List<String>, List<String>) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val favTeams = profile?.favouriteTeams.orEmpty().ifEmpty { listOf("IND", "MCI", "LAL") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxLightBg),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Profile Header Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(MaxDarkBurgundy, MaxCrimson)),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(id = R.string.my_profile),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("profile_edit_button"),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(id = R.string.cd_settings), tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val photo = profile?.photoUrl.orEmpty()
                    if (photo.isNotBlank()) {
                        AsyncImage(
                            model = photo,
                            contentDescription = stringResource(id = R.string.cd_profile_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(3.dp, MaxGold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (profile?.displayName?.firstOrNull() ?: 'M').uppercaseChar().toString(),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Sports Fan" } ?: "Sports Fan",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        if (!profile?.email.isNullOrBlank()) {
                            Text(
                                text = profile?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaxGold,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFF3E2700), modifier = Modifier.size(14.dp))
                                Text(
                                    text = "%,d Virtual Points".format(profile?.virtualPoints ?: 1250L),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF211600),
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Admin Panel Entry (Verified Admin only)
        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("open_admin_panel_card")
                        .clickable(onClick = onOpenAdminPanel),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151923)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaxGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaxGold)
                            }
                            Column {
                                Text(
                                    text = stringResource(id = R.string.admin_panel),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Manage matches, news, banners, users & settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9EA8BC),
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaxGold)
                    }
                }
            }
        }

        // Favourite Teams Row
        item {
            Spacer(modifier = Modifier.height(if (isAdmin) 0.dp else 14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Favourite Teams", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showEditDialog = true }) {
                            Text("Edit", color = MaxPrimaryRed)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        favTeams.take(5).forEach { code ->
                            val color = POPULAR_TEAMS.firstOrNull { it.first == code }?.second ?: 0xFFC4161CL
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                TeamCrestBadge(shortName = code, colorLong = color, size = 44.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(code, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Settings & Actions Menu Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Filled.Notifications,
                        title = "Notifications",
                        subtitle = if (unreadNotifs > 0) "$unreadNotifs unread alerts" else "All caught up",
                        onClick = onOpenNotifications,
                    )
                    ProfileMenuRow(
                        icon = Icons.Filled.Edit,
                        title = "Edit Profile & Preferences",
                        subtitle = profile?.favouriteSports?.joinToString(", ").orEmpty().ifBlank { "Cricket, Football" },
                        onClick = { showEditDialog = true },
                    )
                    ProfileMenuRow(
                        icon = Icons.Filled.Info,
                        title = "About MAX SPORTS",
                        subtitle = "Free live sports scores & fan entertainment",
                        onClick = { showAboutDialog = true },
                    )
                }
            }
        }

        // Free Predictions History
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "My Free Predictions (${predictions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
        if (predictions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Text(
                        text = "Open any upcoming or live match to lock a free prediction using virtual points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5D6472),
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(predictions, key = { it.id }) { pred ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(pred.matchLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Picked ${pred.pickedTeam} • ${pred.pointsWagered} free pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D6472),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFF3CC),
                        ) {
                            Text(
                                text = pred.status,
                                fontFamily = ScoreFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5D4000),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Sign Out button
        item {
            Spacer(modifier = Modifier.height(18.dp))
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaxPrimaryRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = MaxPrimaryRed, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile?.displayName.orEmpty()) }
        var teams by remember { mutableStateOf(profile?.favouriteTeams.orEmpty().toSet()) }
        var sports by remember { mutableStateOf(profile?.favouriteSports.orEmpty().toSet()) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Favourite Teams", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        POPULAR_TEAMS.forEach { (code, _) ->
                            FilterChip(
                                selected = code in teams,
                                onClick = { teams = if (code in teams) teams - code else teams + code },
                                label = { Text(code) },
                            )
                        }
                    }
                    Text("Favourite Sports", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ALL_SPORTS.forEach { sport ->
                            FilterChip(
                                selected = sport in sports,
                                onClick = { sports = if (sport in sports) sports - sport else sports + sport },
                                label = { Text(sport) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(name.ifBlank { "Sports Fan" }, teams.toList(), sports.toList())
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxPrimaryRed),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About MAX SPORTS") },
            text = {
                Text(
                    "MAX SPORTS delivers real-time sports scores, fixtures, breaking news via Google Search grounding, and free virtual-point fan predictions.\n\nNo real-money betting, deposits, or gambling are supported.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = MaxPrimaryRed)
                }
            },
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(icon, contentDescription = null, tint = MaxPrimaryRed, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF5D6472))
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF8C95A6))
    }
}
