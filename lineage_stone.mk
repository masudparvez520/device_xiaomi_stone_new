#
# Copyright (C) 2023-2024 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#


KAMI_RECOVERY_WIFI=true
KAMI_PARALLEL_SIDELOAD := true
KAMI_PARALLEL_OTA := true
KAMI_OFFICIAL := true

# Inherit from those products. Most specific first.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
TARGET_SUPPORTS_OMX_SERVICE := false
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# Inherit from device.
$(call inherit-product, $(LOCAL_PATH)/device.mk)

# Parvez EvoX 7.4 flags (must be set before GMS inherit reads them)
WITH_GMS := true
TARGET_INCLUDE_PHOTOS := true

# Inherit some common Lineage stuff.
$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

# Boot animation
TARGET_SCREEN_HEIGHT := 2400
TARGET_SCREEN_WIDTH := 1080

TARGET_EXCLUDES_AUDIOFX := true

PRODUCT_BRAND := Redmi
PRODUCT_DEVICE := stone
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_MODEL := Redmi Note 12 5G
PRODUCT_NAME := lineage_stone

PRODUCT_GMS_CLIENTID_BASE := android-xiaomi

PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="sunstone_global-user 14 UKQ1.240624.001 OS2.0.5.0.UMQMIXM release-keys" \
    BuildFingerprint=Redmi/sunstone_global/sunstone:14/UKQ1.240624.001/OS2.0.5.0.UMQMIXM:user/release-keys \
    DeviceProduct=sunstone

# Parvez EvoX 7.4: Jelly removed (Chrome/Photos/WebViewGoogle kept via GMS full, Gmail/Maps not in GMS full)
PRODUCT_PACKAGES := $(filter-out Jelly,$(PRODUCT_PACKAGES))
PRODUCT_PRODUCT_PROPERTIES += ro.evolution.maintainer=@Parvez52 ro.maintainer=@Parvez52
