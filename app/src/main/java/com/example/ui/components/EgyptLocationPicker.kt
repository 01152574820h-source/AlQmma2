package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EgyptLocations
import com.example.data.StudentLocation
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.QimmaGold

/**
 * Reusable cascading location selector covering ALL 27 Egyptian Governorates,
 * all major centers/districts (including الواسطى in بني سويف), and the student's school.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EgyptLocationPicker(
    location: StudentLocation,
    onLocationChange: (StudentLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val governorates = remember { EgyptLocations.governorateNames() }
    var govExpanded by remember { mutableStateOf(false) }
    var distExpanded by remember { mutableStateOf(false) }
    val districts = remember(location.governorate) {
        EgyptLocations.districtsFor(location.governorate)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = QimmaGold,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "المحافظة والمركز والمدرسة (للانضمام التلقائي لجروب مدرستك)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }

        // Governorate dropdown
        ExposedDropdownMenuBox(
            expanded = govExpanded,
            onExpandedChange = { govExpanded = !govExpanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = location.governorate,
                onValueChange = {},
                readOnly = true,
                label = { Text("اختر المحافظة (27 محافظة)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = govExpanded) },
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("location_governorate_dropdown"),
            )
            ExposedDropdownMenu(
                expanded = govExpanded,
                onDismissRequest = { govExpanded = false },
            ) {
                governorates.forEach { gov ->
                    DropdownMenuItem(
                        text = { Text(gov) },
                        onClick = {
                            val firstDist = EgyptLocations.districtsFor(gov).firstOrNull().orEmpty()
                            onLocationChange(location.copy(governorate = gov, district = firstDist))
                            govExpanded = false
                        },
                    )
                }
            }
        }

        // District / Center dropdown
        ExposedDropdownMenuBox(
            expanded = distExpanded,
            onExpandedChange = { if (districts.isNotEmpty()) distExpanded = !distExpanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = location.district,
                onValueChange = {},
                readOnly = true,
                enabled = districts.isNotEmpty(),
                label = { Text("اختر المركز / القسم") },
                placeholder = { Text("مثال: الواسطى") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = distExpanded) },
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("location_district_dropdown"),
            )
            ExposedDropdownMenu(
                expanded = distExpanded,
                onDismissRequest = { distExpanded = false },
            ) {
                districts.forEach { dist ->
                    DropdownMenuItem(
                        text = { Text(dist) },
                        onClick = {
                            onLocationChange(location.copy(district = dist))
                            distExpanded = false
                        },
                    )
                }
            }
        }

        // Quick chips for popular centers inside selected governorate
        if (districts.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(districts.take(8)) { dist ->
                    FilterChip(
                        selected = location.district == dist,
                        onClick = { onLocationChange(location.copy(district = dist)) },
                        label = { Text(dist) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        OutlinedTextField(
            value = location.schoolName,
            onValueChange = { onLocationChange(location.copy(schoolName = it)) },
            label = { Text("اسم مدرستك (اختياري للدخول التلقائي لجروب المدرسة)") },
            placeholder = { Text("مثال: مدرسة الواسطى الثانوية بنين") },
            leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("location_school_input"),
        )

        if (location.isComplete) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AccentEmerald.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (location.schoolName.isNotBlank()) {
                        "سيتم ضمّك تلقائياً إلى: جروب «${location.schoolName}» + مركز ${location.district} + محافظة ${location.governorate} ✓"
                    } else {
                        "سيتم ضمّك تلقائياً إلى: مركز ${location.district} + محافظة ${location.governorate} ✓"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentEmerald,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}
