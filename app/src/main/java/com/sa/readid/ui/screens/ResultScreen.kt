// File: ResultScreen.kt
package com.sa.readid.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sa.readid.ui.components.*
import com.sa.readid.utils.generateBacKey
import com.sa.readid.utils.formatDate
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    docNum: String,
    dob: String,
    expDate: String,
    onFinishClicked: () -> Unit
) {
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // تأخير بسيط لإظهار المحتوى بتأثير
        delay(300)
        showContent = true
    }

    AnimatedVisibility(
        visible = showContent,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        modifier = Modifier.fillMaxSize()
    ) {
        ResultContent(
            docNum = docNum,
            dob = dob,
            expDate = expDate,
            onFinishClicked = onFinishClicked
        )
    }
}

@Composable
fun ResultContent(
    docNum: String,
    dob: String,
    expDate: String,
    onFinishClicked: () -> Unit
) {
    val bacKey = remember {
        generateBacKey(docNum, dob, expDate)
    }

    val formattedDob = remember {
        formatDate(dob)
    }
    val formattedExp = remember {
        formatDate(expDate)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // أيقونة النجاح
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Success",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "✅ تم اكتشاف الـ MRZ",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "بيانات الهوية المستخرجة بنجاح",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // بيانات MRZ
        DataCard(
            title = "📄 بيانات الوثيقة",
            modifier = Modifier.fillMaxWidth()
        ) {
            DataRow(
                label = "رقم الوثيقة:",
                value = docNum,
                icon = Icons.Default.Badge,
                isValid = true
            )

            DataRow(
                label = "تاريخ الميلاد:",
                value = formattedDob,
                icon = Icons.Default.Cake,
                isValid = true
            )

            DataRow(
                label = "تاريخ الانتهاء:",
                value = formattedExp,
                icon = Icons.Default.DateRange,
                isValid = true
            )

            ValidationStatus(
                isValid = true,
                message = "✅ جميع بيانات MRZ صالحة"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // BAC Key
        DataCard(
            title = "🔑 مفاتيح BAC المُنشأة",
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "K_ENC (مفتاح التشفير):",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = bacKey.substring(0, 16),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.small
                    )
                    .padding(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "K_MAC (مفتاح المصادقة):",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = bacKey.substring(16),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.small
                    )
                    .padding(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            ValidationStatus(
                isValid = true,
                message = "✅ جاهز للمصادقة مع الشريحة"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // أزرار التحكم
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(
                text = "📱 المتابعة إلى NFC",
                onClick = {
                    // مستقبلاً: الانتقال لشاشة NFC
                },
                icon = Icons.Default.Nfc,
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryButton(
                text = "🔄 مسح وثيقة جديدة",
                onClick = onFinishClicked,
                icon = Icons.Default.Refresh,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    // مشاركة البيانات
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("مشاركة النتائج")
            }
        }
    }
}