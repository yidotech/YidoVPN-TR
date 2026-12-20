package com.yidotech.yidovpntr.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yidotech.yidovpntr.R
import com.yidotech.yidovpntr.core.AppPreferences
import com.yidotech.yidovpntr.core.LanguageManager

@Composable
fun SettingsScreen(
    languageMode: String,
    onLanguageModeChanged: (String) -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var dnsPresetId by remember { mutableStateOf(AppPreferences.getDnsPresetId(context)) }
    var customDnsInput by remember { mutableStateOf(AppPreferences.getCustomDns(context)) }
    var blockAds by remember { mutableStateOf(AppPreferences.isBlockAdsEnabled(context)) }
    var blockTrackers by remember { mutableStateOf(AppPreferences.isBlockTrackersEnabled(context)) }
    var customDomainInput by remember { mutableStateOf("") }
    var customDomains by remember { mutableStateOf(AppPreferences.getCustomDomains(context).sorted()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            color = colors.onBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )

        // Language section
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_language),
                    color = colors.secondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                val options = listOf(
                    LanguageManager.MODE_AUTO to R.string.lang_auto,
                    LanguageManager.MODE_TR to R.string.lang_tr,
                    LanguageManager.MODE_AZ to R.string.lang_az
                )
                options.forEach { (mode, labelRes) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageModeChanged(mode)
                                LanguageManager.setLanguage(context, mode)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = languageMode == mode,
                            onClick = {
                                onLanguageModeChanged(mode)
                                LanguageManager.setLanguage(context, mode)
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(labelRes),
                            color = colors.onSurface,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // DNS section
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_dns),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                AppPreferences.dnsPresets.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                dnsPresetId = preset.id
                                AppPreferences.setDnsPresetId(context, preset.id)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = dnsPresetId == preset.id,
                            onClick = {
                                dnsPresetId = preset.id
                                AppPreferences.setDnsPresetId(context, preset.id)
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (preset.primaryIp.isNotEmpty()) "${preset.label} (${preset.primaryIp})" else preset.label,
                            color = colors.onSurface,
                            fontSize = 14.sp
                        )
                    }
                }
                if (dnsPresetId == "custom") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customDnsInput,
                            onValueChange = { customDnsInput = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.dns_custom_hint), fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (AppPreferences.isValidIpv4(customDnsInput)) {
                                AppPreferences.setCustomDns(context, customDnsInput)
                                Toast.makeText(context, customDnsInput.trim(), Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, context.getString(R.string.dns_invalid_error), Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        }

        // Ad & domain blocking section
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_blocking),
                    color = colors.secondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.blocking_enable_ads), color = colors.onSurface, fontSize = 14.sp)
                    Switch(
                        checked = blockAds,
                        onCheckedChange = {
                            blockAds = it
                            AppPreferences.setBlockAdsEnabled(context, it)
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.blocking_enable_trackers), color = colors.onSurface, fontSize = 14.sp)
                    Switch(
                        checked = blockTrackers,
                        onCheckedChange = {
                            blockTrackers = it
                            AppPreferences.setBlockTrackersEnabled(context, it)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customDomainInput,
                        onValueChange = { customDomainInput = it },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.blocking_custom_hint), fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        if (AppPreferences.addCustomDomain(context, customDomainInput)) {
                            customDomainInput = ""
                            customDomains = AppPreferences.getCustomDomains(context).sorted()
                        } else {
                            Toast.makeText(context, context.getString(R.string.error_domain_invalid), Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text(stringResource(R.string.action_add))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (customDomains.isEmpty()) {
                    Text(
                        text = stringResource(R.string.blocking_custom_empty),
                        color = colors.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                } else {
                    customDomains.forEach { domain ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = domain, color = colors.onSurface, fontSize = 13.sp)
                            IconButton(onClick = {
                                AppPreferences.removeCustomDomain(context, domain)
                                customDomains = AppPreferences.getCustomDomains(context).sorted()
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.action_remove),
                                    tint = colors.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // General / About card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAbout() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.action_open_about),
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = stringResource(R.string.settings_free_badge),
                        color = colors.secondary,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = colors.primary
                )
            }
        }
    }
}
