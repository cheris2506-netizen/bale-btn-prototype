package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BaleTab
import com.example.data.BankAccount
import com.example.data.MembershipTier
import com.example.data.PersonaState
import com.example.data.QuickActionType
import com.example.data.formatRupiah
import com.example.ui.theme.BaleBorder
import com.example.ui.theme.BaleSuccess
import com.example.ui.theme.BaleSuccessSoft
import com.example.ui.theme.BaleSurface
import com.example.ui.theme.BaleTextPrimary
import com.example.ui.theme.BaleTextSecondary
import com.example.ui.theme.BtnBlue
import com.example.ui.theme.BtnDeepNavy
import com.example.ui.theme.BtnLightBlue
import com.example.ui.theme.BtnLogoBlue
import com.example.ui.theme.BtnRed
import com.example.ui.theme.BtnRedSoft
import com.example.ui.theme.BtnSecondaryBlue
import com.example.ui.theme.TierBronze
import com.example.ui.theme.TierBronzeSoft
import com.example.ui.theme.TierGold
import com.example.ui.theme.TierGoldSoft
import com.example.ui.theme.TierSilver
import com.example.ui.theme.TierSilverSoft

@Composable
fun BaleWordmark(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "balé",
      style = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        letterSpacing = (-0.6).sp,
      ),
      color = BtnDeepNavy,
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = "by",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
      color = BaleTextSecondary,
      modifier = Modifier.padding(top = 4.dp),
    )
    Spacer(modifier = Modifier.width(3.dp))
    Image(
      painter = painterResource(id = R.drawable.btn_logo),
      contentDescription = "Logo Bank BTN",
      contentScale = ContentScale.Fit,
      modifier = Modifier.height(17.dp),
    )
  }
}

@Composable
fun SimulationBadge(
  modifier: Modifier = Modifier,
  label: String = "Data Simulasi",
  onDark: Boolean = false,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = if (onDark) Color.White.copy(alpha = 0.16f) else BtnLightBlue,
    border = BorderStroke(
      width = 1.dp,
      color = if (onDark) Color.White.copy(alpha = 0.28f) else BtnSecondaryBlue.copy(alpha = 0.22f),
    ),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
      color = if (onDark) Color.White else BtnBlue,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

fun tierColors(tier: MembershipTier): Pair<Color, Color> = when (tier) {
  MembershipTier.BRONZE -> TierBronze to TierBronzeSoft
  MembershipTier.SILVER -> TierSilver to TierSilverSoft
  MembershipTier.GOLD -> TierGold to TierGoldSoft
}

@Composable
fun MembershipBadge(
  tier: MembershipTier,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val (fg, bg) = tierColors(tier)
  val baseMod = if (onClick != null) {
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(999.dp))
      .clickable(onClick = onClick)
  } else modifier

  Surface(
    modifier = baseMod,
    shape = RoundedCornerShape(999.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.WorkspacePremium,
        contentDescription = tier.badgeLabel,
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = tier.badgeLabel,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = fg,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun BaleHeader(
  persona: PersonaState,
  onPointsClick: () -> Unit,
  onPersonaSwitchClick: () -> Unit,
  onNotificationsClick: () -> Unit,
  onReceiptsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val unreadCount = persona.notifications.count { !it.isRead }
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
  ) {
    // Top row: wordmark + balé Poin pill + Demo persona switcher
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      BaleWordmark()

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // balé Poin pill
        Surface(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onPointsClick)
            .testTag("header_points_button"),
          shape = RoundedCornerShape(999.dp),
          color = BaleSurface,
          border = BorderStroke(1.dp, BaleBorder),
          shadowElevation = 1.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Stars,
              contentDescription = "balé Poin",
              tint = TierGold,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${persona.balePoints} Poin",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = BaleTextPrimary,
              maxLines = 1,
            )
          }
        }

        // Prototype Demo Persona Switcher chip
        Surface(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onPersonaSwitchClick)
            .testTag("persona_switcher_button"),
          shape = RoundedCornerShape(999.dp),
          color = BtnLightBlue,
          border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.25f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.SwapHoriz,
              contentDescription = "Ganti persona demo",
              tint = BtnBlue,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "Demo",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = BtnBlue,
              maxLines = 1,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Greeting row inspired by wondr header layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onPointsClick)
          .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(BtnBlue, BtnLogoBlue))
            ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = persona.userName.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "Halo, ${persona.userName}!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = BaleTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            MembershipBadge(tier = persona.membershipTier)
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onNotificationsClick,
          modifier = Modifier.testTag("notifications_button"),
        ) {
          Box {
            Icon(
              imageVector = Icons.Outlined.Notifications,
              contentDescription = "Notifikasi",
              tint = BaleTextPrimary,
              modifier = Modifier.size(22.dp),
            )
            if (unreadCount > 0) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .align(Alignment.TopEnd)
                  .clip(CircleShape)
                  .background(BtnRed)
              )
            }
          }
        }
        IconButton(
          onClick = onReceiptsClick,
          modifier = Modifier.testTag("receipts_history_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ReceiptLong,
            contentDescription = "Bukti Transaksi",
            tint = BaleTextPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
fun BaleSegmentedTabs(
  activeTab: BaleTab,
  onTabSelected: (BaleTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    shape = RoundedCornerShape(999.dp),
    color = BaleSurface,
    border = BorderStroke(1.dp, BaleBorder),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      BaleTab.entries.forEach { tab ->
        val selected = tab == activeTab
        val bgColor by animateColorAsState(
          targetValue = if (selected) BtnBlue else Color.Transparent,
          animationSpec = tween(220),
          label = "tab_bg",
        )
        val textColor by animateColorAsState(
          targetValue = if (selected) Color.White else BaleTextSecondary,
          animationSpec = tween(220),
          label = "tab_fg",
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable { onTabSelected(tab) }
            .testTag("tab_${tab.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = textColor,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun AccountSummaryCard(
  account: BankAccount,
  hideBalance: Boolean,
  onToggleHide: () -> Unit,
  onCardClick: () -> Unit,
  onViewAllClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onCardClick)
      .testTag("account_summary_card"),
    shape = RoundedCornerShape(20.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(BtnBlue, BtnDeepNavy)
          )
        )
        .padding(18.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(BtnRed)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = account.productName,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color.White.copy(alpha = 0.16f),
            ) {
              Text(
                text = account.status,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          SimulationBadge(label = "Simulasi", onDark = true)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = account.accountNumberMasked,
          style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp),
          color = Color.White.copy(alpha = 0.80f),
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "Saldo Tersedia",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White.copy(alpha = 0.78f),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = if (hideBalance) "Rp ••••••••" else formatRupiah(account.balance),
              style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                letterSpacing = (-0.5).sp,
              ),
              color = Color.White,
              modifier = Modifier.testTag("account_balance_text"),
            )
            IconButton(
              onClick = onToggleHide,
              modifier = Modifier.testTag("toggle_balance_visibility"),
            ) {
              Icon(
                imageVector = if (hideBalance) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                contentDescription = if (hideBalance) "Tampilkan saldo" else "Sembunyikan saldo",
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onViewAllClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("view_all_accounts_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Lihat semua rekening & detail",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
          )
          Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun QuickActionsRow(
  onActionClick: (QuickActionType) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val items = listOf(
      Triple(QuickActionType.TRANSFER, Icons.Rounded.Send, BtnBlue to BtnLightBlue),
      Triple(QuickActionType.QRIS, Icons.Rounded.QrCodeScanner, BtnRed to BtnRedSoft),
      Triple(QuickActionType.BAYAR, Icons.Rounded.Receipt, BtnSecondaryBlue to BtnLightBlue),
      Triple(QuickActionType.TOP_UP, Icons.Rounded.AccountBalanceWallet, BaleSuccess to BaleSuccessSoft),
    )
    items.forEach { (action, icon, colors) ->
      Column(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(14.dp))
          .clickable { onActionClick(action) }
          .padding(vertical = 8.dp)
          .testTag("quick_action_${action.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.size(52.dp),
          shape = RoundedCornerShape(16.dp),
          color = colors.second,
          border = BorderStroke(1.dp, colors.first.copy(alpha = 0.14f)),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = action.title,
              tint = colors.first,
              modifier = Modifier.size(24.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = action.title,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = BaleTextPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun BaleProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  heightDp: Int = 8,
  color: Color = BtnBlue,
  trackColor: Color = BtnLightBlue,
) {
  val animated by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 450),
    label = "progress_anim",
  )
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(heightDp.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(trackColor),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(animated)
        .fillMaxHeight()
        .clip(RoundedCornerShape(999.dp))
        .background(color),
    )
  }
}

@Composable
fun SubScreenTopBar(
  title: String,
  subtitle: String? = null,
  onBack: () -> Unit,
  trailing: @Composable (() -> Unit)? = null,
) {
  Surface(
    color = BaleSurface,
    shadowElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("subscreen_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Kembali",
          tint = BaleTextPrimary,
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = BaleTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (trailing != null) {
        trailing()
      } else {
        SimulationBadge(modifier = Modifier.padding(end = 8.dp), label = "Simulasi")
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = BaleTextPrimary,
    )
    if (actionLabel != null && onActionClick != null) {
      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onActionClick)
          .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = BtnBlue,
        )
      }
    }
  }
}

@Composable
fun InfoPill(
  text: String,
  color: Color,
  bgColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = bgColor,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = color,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun IconChipRow(
  icon: ImageVector,
  iconColor: Color,
  iconBg: Color,
  title: String,
  subtitle: String,
  trailingText: String? = null,
  trailingColor: Color = BaleTextPrimary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      modifier = Modifier.size(42.dp),
      shape = RoundedCornerShape(12.dp),
      color = iconBg,
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconColor,
          modifier = Modifier.size(21.dp),
        )
      }
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = BaleTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = BaleTextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailingText != null) {
      Text(
        text = trailingText,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = trailingColor,
      )
      Spacer(modifier = Modifier.width(4.dp))
    }
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = BaleTextSecondary,
      modifier = Modifier.size(18.dp),
    )
  }
}
