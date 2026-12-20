package com.yidotech.yidovpntr.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yidotech.yidovpntr.R
import com.yidotech.yidovpntr.core.AppPreferences
import com.yidotech.yidovpntr.core.DomainBlocklist
import com.yidotech.yidovpntr.core.VpnRuntimeState
import com.yidotech.yidovpntr.core.VpnStatus
import com.yidotech.yidovpntr.core.YidoVpnService

@Composable
fun HomeScreen(
    runtimeState: VpnRuntimeState,
    onStartVpn: () -> Unit,
    onStopVpn: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var blockAds by remember { mutableStateOf(AppPreferences.isBlockAdsEnabled(context)) }
    val activeDns = AppPreferences.resolveActiveDns(context)
    val customDomains = AppPreferences.getCustomDomains(context)
    val totalBlocked = DomainBlocklist.activeBlockedCount(
        blockAds = blockAds,
        blockTrackers = AppPreferences.isBlockTrackersEnabled(context),
        customDomains = customDomains
    )

    val isConnected = runtimeState.status == VpnStatus.CONNECTED
    val isBusy = runtimeState.status == VpnStatus.CONNECTING || runtimeState.status == VpnStatus.DISCONNECTING
    val ringColor by animateColorAsState(
        targetValue = when (runtimeState.status) {
            VpnStatus.CONNECTED -> colors.secondary
            VpnStatus.CONNECTING, VpnStatus.DISCONNECTING -> colors.primary
            VpnStatus.ERROR -> colors.error
            VpnStatus.DISCONNECTED -> colors.primary.copy(alpha = 0.65f)
        },
        label = "ring_color"
    )

    val statusText = when (runtimeState.status) {
        VpnStatus.DISCONNECTED -> stringResource(R.string.status_disconnected)
        VpnStatus.CONNECTING -> stringResource(R.string.status_connecting)
        VpnStatus.CONNECTED -> stringResource(R.string.status_connected)
        VpnStatus.DISCONNECTING -> stringResource(R.string.status_disconnecting)
        VpnStatus.ERROR -> stringResource(R.string.status_error)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header brand row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.yidovpn_logo),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, colors.primary, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = colors.onBackground,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        color = colors.secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Text(
                text = stringResource(R.string.brand_name),
                color = colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        // Main power button
        Box(
            modifier = Modifier
                .size(196.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ringColor.copy(alpha = 0.25f), colors.background)
                    )
                )
                .border(4.dp, ringColor, CircleShape)
                .clickable(enabled = !isBusy) {
                    if (isConnected) onStopVpn() else onStartVpn()
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = statusText,
                    tint = ringColor,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isConnected) stringResource(R.string.action_disconnect)
                    else stringResource(R.string.action_connect),
                    color = colors.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = statusText,
            color = ringColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isConnected) stringResource(R.string.home_subtitle_connected)
            else stringResource(R.string.home_subtitle_disconnected),
            color = colors.onBackground.copy(alpha = 0.72f),
            fontSize = 13.sp
        )

        if (!runtimeState.lastError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.error.copy(alpha = 0.16f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = runtimeState.lastError,
                    color = colors.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Metrics row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.home_metric_uptime),
                value = YidoVpnService.formatUptime(runtimeState.uptimeSeconds)
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.home_metric_dns),
                value = activeDns
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.home_metric_blocked),
                value = totalBlocked.toString()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick ad-block toggle card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = colors.secondary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_quick_adblock),
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = stringResource(R.string.home_quick_adblock_desc),
                            color = colors.onSurface.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                }
                Switch(
                    checked = blockAds,
                    onCheckedChange = { enabled ->
                        blockAds = enabled
                        AppPreferences.setBlockAdsEnabled(context, enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onSecondary,
                        checkedTrackColor = colors.secondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Active DNS card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dns,
                    contentDescription = null,
                    tint = colors.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.home_quick_dns),
                        color = colors.onSurface.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = activeDns,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        if (!runtimeState.nativeEngineAttached) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.home_engine_notice),
                        color = colors.onSurface.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = colors.onSurface.copy(alpha = 0.6f),
                fontSize = 11.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = colors.secondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
