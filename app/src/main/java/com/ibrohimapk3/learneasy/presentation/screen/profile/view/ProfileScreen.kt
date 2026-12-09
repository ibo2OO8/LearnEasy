package com.ibrohimapk3.learneasy.presentation.screen.profile.view

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.core.component.BottomBarSpacer
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.profile.viewmodel.ProfileViewModel
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.LanguageSettingsCard
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.NameSettingsCard
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.ReviewSettingsCard
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.ThirdlyBlue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

private val ProfileText = Color(0xFF172554)
private val ProfileMuted = Color(0xFF7C8AA5)
private val ProfileCardBlue = Color(0xFFE3F0FF)

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.savePhoto(uri.toString())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ThirdlyBlue),
    ) {
        // TopBar прозрачный и берёт цвет родителя, а фон профиля голубой, поэтому подложка белая
        Box(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            TopBar(onClick = onBack, text = stringResource(R.string.profile_title))
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                ProfileIdentityCard(
                    name = state.name?.takeIf(String::isNotBlank)
                        ?: stringResource(R.string.home_default_name),
                    photoUri = state.photoUri,
                    onChangePhoto = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )

                ProfileStatsCard(
                    favoriteWords = state.favoriteWords,
                    streakDays = state.streakDays,
                    level = state.level,
                )

                Text(
                    text = stringResource(R.string.profile_settings_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                )

                NameSettingsCard(onNameSaved = viewModel::onNameSaved)
                LanguageSettingsCard(onLanguageChanged = onLanguageChanged)
                ReviewSettingsCard()

                BottomBarSpacer()
            }
        }
    }
}

@Composable
private fun ProfileIdentityCard(
    name: String,
    photoUri: String?,
    onChangePhoto: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoUri) {
        value = withContext(Dispatchers.IO) {
            photoUri?.let { rawUri ->
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(rawUri))?.use {
                        BitmapFactory.decodeStream(it)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(116.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(ProfileCardBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap!!,
                            contentDescription = stringResource(R.string.profile_photo_description),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(62.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onChangePhoto,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.profile_change_photo),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Spacer(Modifier.width(18.dp))
            Column {
                Text(
                    text = name,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileText,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.profile_subtitle),
                    fontSize = 16.sp,
                    color = ProfileMuted,
                )
            }
        }
    }
}

@Composable
private fun ProfileStatsCard(
    favoriteWords: Int,
    streakDays: Int,
    level: String,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileCardBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileStat(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.MenuBook,
                value = favoriteWords.toString(),
                label = stringResource(R.string.profile_favorite_words),
                tint = Color(0xFF2584E8),
            )
            ProfileStat(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.LocalFireDepartment,
                value = streakDays.toString(),
                label = stringResource(R.string.profile_streak),
                tint = Color(0xFFF59E0B),
            )
            ProfileStat(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.EmojiEvents,
                value = level,
                label = stringResource(R.string.profile_level),
                tint = Color(0xFFF4B400),
            )
        }
    }
}

@Composable
private fun ProfileStat(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(8.dp))
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ProfileText)
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = ProfileMuted,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
        )
    }
}
