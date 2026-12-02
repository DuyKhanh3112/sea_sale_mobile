package com.example.seasalemobile.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seasalemobile.config.OdooConfig
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.components.SeaMobileLogoMark
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.theme.SeaMobileColors
import kotlinx.coroutines.launch

private enum class AuthMode {
    LOGIN,
    REGISTER,
}

@Composable
fun LoginScreen(
    initialConfig: OdooServerConfig = OdooConfig.default,
    onAuthenticate: suspend (OdooServerConfig) -> Result<Unit>,
    onRegister: suspend (fullName: String, login: String, password: String, phone: String?) -> Result<OdooServerConfig>,
    onSignInSuccess: (OdooServerConfig) -> Unit,
) {
    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }

    // Login state (Server URL & Database are hidden and taken from initialConfig / OdooConfig.default)
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    // Register state
    var regFullName by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regConfirmVisible by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface)
            .systemBarsPadding(),
    ) {
        // Subtle Ambient Glow Behind Brand
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(SeaMobileColors.PrimaryContainer.copy(alpha = 0.08f)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-10).dp)
                .size(140.dp)
                .clip(CircleShape)
                .background(SeaMobileColors.SecondaryContainer.copy(alpha = 0.14f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // App Logo & Brand Header
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shadowElevation = 6.dp,
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        SeaMobileLogoMark(modifier = Modifier.fillMaxSize())
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp),
                    shape = CircleShape,
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PulsingStatusDot(size = 10.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Sea Mobile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SeaMobileColors.OnSurface,
                )
                Surface(
                    color = SeaMobileColors.PrimaryContainer,
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text(
                        text = "V20",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.OnPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Enterprise Sales & Order Engine",
                style = MaterialTheme.typography.bodySmall,
                color = SeaMobileColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Clean Status Pill (no Server URL or Database exposed)
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(999.dp),
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    PulsingStatusDot(size = 8.dp)
                    Text(
                        text = "Odoo 20 Cloud",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.OnSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.OutlineVariant,
                    )
                    Text(
                        text = "Ready",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.Emerald600,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Interactive Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0xFF0F172A).copy(alpha = 0.08f),
                    ),
                shape = RoundedCornerShape(16.dp),
                color = SeaMobileColors.SurfaceContainerLowest,
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Auth Mode Segmented Tabs (Đăng nhập / Đăng ký)
                    Surface(
                        color = SeaMobileColors.SurfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AuthTabPill(
                                label = "Đăng nhập",
                                selected = authMode == AuthMode.LOGIN,
                                enabled = !isSubmitting,
                                onClick = {
                                    authMode = AuthMode.LOGIN
                                    errorMessage = null
                                },
                                modifier = Modifier.weight(1f),
                            )
                            AuthTabPill(
                                label = "Đăng ký",
                                selected = authMode == AuthMode.REGISTER,
                                enabled = !isSubmitting,
                                onClick = {
                                    authMode = AuthMode.REGISTER
                                    errorMessage = null
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = authMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                    ) { mode ->
                        if (mode == AuthMode.LOGIN) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Column {
                                    Text(
                                        text = "Chào mừng trở lại",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SeaMobileColors.OnSurface,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Đăng nhập để quản lý sản phẩm, giỏ hàng và đơn hàng",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                }

                                // Username
                                OdooFormField(
                                    label = "Tài khoản / Email",
                                    value = username,
                                    onValueChange = {
                                        username = it
                                        errorMessage = null
                                    },
                                    placeholder = "Nhập tên đăng nhập",
                                    leadingIcon = AppIcons.AccountCircle,
                                    leadingTint = SeaMobileColors.Primary,
                                )

                                // Password
                                OdooFormField(
                                    label = "Mật khẩu",
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        errorMessage = null
                                    },
                                    placeholder = "Nhập mật khẩu",
                                    leadingIcon = AppIcons.Key,
                                    leadingTint = SeaMobileColors.Outline,
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable { passwordVisible = !passwordVisible },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (passwordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
                                                contentDescription = "Toggle password",
                                                tint = SeaMobileColors.Outline,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    },
                                )

                                if (errorMessage != null) {
                                    ErrorBanner(message = errorMessage.orEmpty())
                                }

                                // Remember Me & Forgot Password
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { rememberMe = !rememberMe },
                                    ) {
                                        Checkbox(
                                            checked = rememberMe,
                                            onCheckedChange = { rememberMe = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = SeaMobileColors.Primary,
                                                uncheckedColor = SeaMobileColors.Outline,
                                            ),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Ghi nhớ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SeaMobileColors.OnSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = "Quên mật khẩu?",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.Primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable {
                                            errorMessage = "Liên hệ quản trị viên để đặt lại mật khẩu tài khoản."
                                        },
                                    )
                                }

                                // Primary Gradient CTA Button
                                PrimaryGradientButton(
                                    label = "Đăng nhập",
                                    loadingLabel = "Đang đăng nhập...",
                                    isLoading = isSubmitting,
                                    onClick = {
                                        if (username.isBlank() || password.isBlank()) {
                                            errorMessage = "Vui lòng nhập đầy đủ Tài khoản và Mật khẩu."
                                        } else {
                                            val candidate = OdooServerConfig(
                                                serverUrl = initialConfig.serverUrl,
                                                database = initialConfig.database,
                                                username = username.trim(),
                                                password = password,
                                            )
                                            errorMessage = null
                                            isSubmitting = true
                                            coroutineScope.launch {
                                                val authResult = onAuthenticate(candidate)
                                                isSubmitting = false
                                                authResult.onSuccess {
                                                    onSignInSuccess(candidate)
                                                }.onFailure { err ->
                                                    errorMessage = err.message ?: "Đăng nhập thất bại. Vui lòng kiểm tra lại."
                                                }
                                            }
                                        }
                                    },
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "Chưa có tài khoản? ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                    Text(
                                        text = "Đăng ký ngay",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.Primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable(enabled = !isSubmitting) {
                                            authMode = AuthMode.REGISTER
                                            errorMessage = null
                                        },
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column {
                                    Text(
                                        text = "Tạo tài khoản mới",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SeaMobileColors.OnSurface,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Đăng ký tài khoản bán hàng mới trên hệ thống",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                }

                                OdooFormField(
                                    label = "Họ và tên *",
                                    value = regFullName,
                                    onValueChange = {
                                        regFullName = it
                                        errorMessage = null
                                    },
                                    placeholder = "Nguyễn Văn A",
                                    leadingIcon = AppIcons.Person,
                                    leadingTint = SeaMobileColors.Primary,
                                )

                                OdooFormField(
                                    label = "Tên đăng nhập / Email *",
                                    value = regUsername,
                                    onValueChange = {
                                        regUsername = it
                                        errorMessage = null
                                    },
                                    placeholder = "nhanvien01 hoặc email@domain.com",
                                    leadingIcon = AppIcons.AccountCircle,
                                    leadingTint = SeaMobileColors.Secondary,
                                )

                                OdooFormField(
                                    label = "Số điện thoại",
                                    value = regPhone,
                                    onValueChange = {
                                        regPhone = it
                                        errorMessage = null
                                    },
                                    placeholder = "0901234567",
                                    leadingIcon = AppIcons.Phone,
                                    leadingTint = SeaMobileColors.Outline,
                                )

                                OdooFormField(
                                    label = "Mật khẩu *",
                                    value = regPassword,
                                    onValueChange = {
                                        regPassword = it
                                        errorMessage = null
                                    },
                                    placeholder = "Tối thiểu 4 ký tự",
                                    leadingIcon = AppIcons.Key,
                                    leadingTint = SeaMobileColors.Outline,
                                    visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable { regPasswordVisible = !regPasswordVisible },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (regPasswordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
                                                contentDescription = "Toggle password",
                                                tint = SeaMobileColors.Outline,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    },
                                )

                                OdooFormField(
                                    label = "Xác nhận mật khẩu *",
                                    value = regConfirmPassword,
                                    onValueChange = {
                                        regConfirmPassword = it
                                        errorMessage = null
                                    },
                                    placeholder = "Nhập lại mật khẩu",
                                    leadingIcon = AppIcons.Lock,
                                    leadingTint = SeaMobileColors.Outline,
                                    visualTransformation = if (regConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable { regConfirmVisible = !regConfirmVisible },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (regConfirmVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
                                                contentDescription = "Toggle confirm password",
                                                tint = SeaMobileColors.Outline,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    },
                                )

                                if (errorMessage != null) {
                                    ErrorBanner(message = errorMessage.orEmpty())
                                }

                                PrimaryGradientButton(
                                    label = "Đăng ký & Đăng nhập",
                                    loadingLabel = "Đang tạo tài khoản...",
                                    isLoading = isSubmitting,
                                    onClick = {
                                        when {
                                            regFullName.isBlank() -> {
                                                errorMessage = "Vui lòng nhập họ và tên."
                                            }
                                            regUsername.isBlank() -> {
                                                errorMessage = "Vui lòng nhập tên đăng nhập hoặc email."
                                            }
                                            regPassword.length < 4 -> {
                                                errorMessage = "Mật khẩu phải có ít nhất 4 ký tự."
                                            }
                                            regPassword != regConfirmPassword -> {
                                                errorMessage = "Mật khẩu xác nhận không khớp."
                                            }
                                            else -> {
                                                errorMessage = null
                                                isSubmitting = true
                                                coroutineScope.launch {
                                                    val regResult = onRegister(
                                                        regFullName.trim(),
                                                        regUsername.trim(),
                                                        regPassword,
                                                        regPhone.trim().takeIf { it.isNotEmpty() },
                                                    )
                                                    isSubmitting = false
                                                    regResult.onSuccess { createdConfig ->
                                                        username = createdConfig.username
                                                        password = createdConfig.password
                                                        onSignInSuccess(createdConfig)
                                                    }.onFailure { err ->
                                                        errorMessage = err.message ?: "Không thể đăng ký tài khoản."
                                                    }
                                                }
                                            }
                                        }
                                    },
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "Đã có tài khoản? ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                    Text(
                                        text = "Đăng nhập",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.Primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable(enabled = !isSubmitting) {
                                            authMode = AuthMode.LOGIN
                                            errorMessage = null
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = AppIcons.VerifiedUser,
                    contentDescription = null,
                    tint = SeaMobileColors.Emerald600,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Secure SSL 256-bit • Config Managed",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaMobileColors.OnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sea Mobile Sales • v20.4.1",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = SeaMobileColors.Outline,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun AuthTabPill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) SeaMobileColors.SurfaceContainerLowest else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) SeaMobileColors.Primary else SeaMobileColors.OnSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun PrimaryGradientButton(
    label: String,
    loadingLabel: String,
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(SeaMobileColors.PrimaryContainer, SeaMobileColors.Secondary),
                ),
            )
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = SeaMobileColors.OnPrimary,
                    strokeWidth = 2.dp,
                )
                Text(
                    text = loadingLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = SeaMobileColors.OnPrimary,
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = SeaMobileColors.OnPrimary,
                )
                Icon(
                    imageVector = AppIcons.ArrowForward,
                    contentDescription = null,
                    tint = SeaMobileColors.OnPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = SeaMobileColors.ErrorContainer,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = SeaMobileColors.OnErrorContainer,
            modifier = Modifier.fillMaxWidth().padding(10.dp),
        )
    }
}

@Composable
private fun OdooFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    leadingTint: Color,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SeaMobileColors.OnSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )

        Surface(
            color = SeaMobileColors.SurfaceContainerLow,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingTint,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.Outline,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        visualTransformation = visualTransformation,
                        cursorBrush = SolidColor(SeaMobileColors.Primary),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = SeaMobileColors.OnSurface,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (trailingContent != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    trailingContent()
                }
            }
        }
    }
}
