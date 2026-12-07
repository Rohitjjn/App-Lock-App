package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * SafeLock "Field Ledger" palette.
 *
 * The app is a register of what is locked, so the surface is a library reading
 * sign-in sheet: cool white paper, a green-ruled column margin, ink that is
 * almost black-green, a clerk's green stamp for "on", a clay stamp for "paused"
 * and a gold hairline for things that need attention. Colour is used as a stamp,
 * never as decoration, and every text pair below is measured at AA (4.5:1) or
 * better against the surface it sits on.
 *
 *   paper        #EFF0EA  the sheet the page is ruled on
 *   column       #F7F8F4  a lifted entry card / field
 *   rule         #D8DBD0  hairlines and dividers
 *   ink          #19211D  headings and body
 *   ink-muted    #5B655E  secondary copy (5.28:1 on paper)
 *   stamp-green  #1F6B57  shield on, primary action, active nav (5.55:1 on paper)
 *   stamp-clay   #A3522E  paused / destructive (4.82:1 on paper)
 *   vellum-gold  #7A5B22  needs attention (5.47:1 on paper)
 */

// Light — the ruled sheet
val SlPaper = Color(0xFFEFF0EA)
val SlColumn = Color(0xFFF7F8F4)
val SlColumnShade = Color(0xFFE9EBE2)
val SlRule = Color(0xFFD8DBD0)
val SlRuleStrong = Color(0xFFBCBFB2)
val SlInk = Color(0xFF19211D)
val SlInkMuted = Color(0xFF5B655E)
val SlStampGreen = Color(0xFF1F6B57)
val SlStampGreenWash = Color(0xFFDDE9E1)
val SlStampGreenInk = Color(0xFF143D31)
val SlStampClay = Color(0xFFA3522E)
val SlStampClayWash = Color(0xFFF0E1D6)
val SlVellumGold = Color(0xFF7A5B22)
val SlVellumGoldWash = Color(0xFFF1E7CF)
val SlAlert = Color(0xFFA02B18)
val SlAlertWash = Color(0xFFF5DCD6)

// Dark — the same ledger read at night, not an inversion
val SlNightPaper = Color(0xFF171C18)
val SlNightColumn = Color(0xFF1E241F)
val SlNightColumnShade = Color(0xFF242B25)
val SlNightRule = Color(0xFF333B34)
val SlNightRuleStrong = Color(0xFF4A544B)
val SlNightInk = Color(0xFFE8EAE3)
val SlNightInkMuted = Color(0xFFB9C2B9)
val SlNightStampGreen = Color(0xFF79C2A5)
val SlNightStampGreenWash = Color(0xFF25392F)
val SlNightStampGreenInk = Color(0xFFCFE6DA)
val SlNightStampClay = Color(0xFFE0906A)
val SlNightStampClayWash = Color(0xFF3B2A21)
val SlNightVellumGold = Color(0xFFD3A75E)
val SlNightVellumGoldWash = Color(0xFF3A3122)
val SlNightAlert = Color(0xFFF2A48F)
val SlNightAlertWash = Color(0xFF42241E)

// ---------------------------------------------------------------------------
// Token names consumed by the screens. Kept as the SafeLock* vocabulary so the
// restyle does not rename anything callers rely on.
// ---------------------------------------------------------------------------
val SafeLockCanvas = SlPaper
val SafeLockSurface = SlColumn
val SafeLockSurfaceRaised = SlColumnShade
val SafeLockSurfaceDeep = SlColumnShade
val SafeLockOutline = SlRule
val SafeLockInk = SlInk
val SafeLockInkMuted = SlInkMuted
val SafeLockClay = SlStampGreen
val SafeLockClayContainer = SlStampGreenWash
val SafeLockSage = SlVellumGold
val SafeLockGold = SlVellumGold

val SafeLockDarkCanvas = SlNightPaper
val SafeLockDarkSurface = SlNightColumn
val SafeLockDarkSurfaceRaised = SlNightColumnShade
val SafeLockDarkSurfaceDeep = SlNightColumnShade
val SafeLockDarkOutline = SlNightRule
val SafeLockDarkInk = SlNightInk
val SafeLockDarkInkMuted = SlNightInkMuted
val SafeLockDarkClay = SlNightStampGreen
val SafeLockDarkClayContainer = SlNightStampGreenWash
val SafeLockDarkSage = SlNightVellumGold
val SafeLockDarkGold = SlNightVellumGold

// Legacy token names from the xAI-minimalist pass. They resolve to the ledger
// palette so the pre-existing screens keep compiling during the restyle.
val XaiCanvas = SafeLockDarkCanvas
val XaiCanvasSoft = SafeLockDarkSurfaceRaised
val XaiCanvasCard = SafeLockDarkSurface
val XaiCanvasMid = SafeLockDarkSurfaceDeep
val XaiHairline = SafeLockDarkOutline
val XaiWhite = SafeLockDarkInk
val XaiOnWhite = SafeLockDarkCanvas
val XaiMuteText = SafeLockDarkInkMuted
val XaiBodyText = SafeLockDarkInkMuted
val XaiLightCanvas = SafeLockCanvas
val XaiLightCanvasSoft = SafeLockSurfaceRaised
val XaiLightCanvasCard = SafeLockSurface
val XaiLightCanvasMid = SafeLockSurfaceDeep
val XaiLightHairline = SafeLockOutline
val XaiBlack = SafeLockInk
val XaiLightMuteText = SafeLockInkMuted
val XaiLightBodyText = SafeLockInk
val XaiSunsetOrange = SlStampClay
val XaiSunsetSoft = Color(0xFFD9A98F)
val XaiDuskPurple = SlStampGreen
val XaiTwilight = SlStampGreenWash
val XaiBreeze = SlColumnShade

val Purple80 = XaiTwilight
val PurpleGrey80 = XaiMuteText
val Pink80 = XaiBreeze
val Purple40 = XaiDuskPurple
val PurpleGrey40 = XaiMuteText
val Pink40 = XaiSunsetOrange
val AppAccent = SafeLockClay
val AppTextLight = SafeLockDarkInkMuted
val AppBgLight = SafeLockDarkCanvas
val AppTextDark = SafeLockDarkInk
val AppBgDark = SafeLockDarkCanvas
