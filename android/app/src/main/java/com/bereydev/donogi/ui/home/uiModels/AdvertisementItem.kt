package com.bereydev.donogi.ui.home.uiModels

interface AdvertisementItem

data class AdvertisementPerfectMatchHeader(val isEmpty: Boolean): AdvertisementItem
data object AdvertisementNotPerfectMatchHeader: AdvertisementItem
data object AdvertisementHeader: AdvertisementItem