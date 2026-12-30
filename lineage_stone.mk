#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

# Inherit from those products. Most specific first.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit.mk)
TARGET_SUPPORTS_OMX_SERVICE := false
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# Inherit from device.
$(call inherit-product, $(LOCAL_PATH)/device.mk)

# ZeroOne maintainer + GApps (must be set before inheriting common)
ZEROONE_MAINTAINER := @Parvez52
WITH_GMS := true
TARGET_SUPPORTS_BLUR := true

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

TARGET_DISABLE_MATLOG:= true
TARGET_SUPPORTS_QUICK_TAP:= false
TARGET_OPTIMIZED_DEXOPT:= true
TARGET_FACE_UNLOCK_SUPPORTED:= true
TARGET_ENABLE_FP_OVERRIDE:= false
SURFACE_FLINGER_BOOST:= true
USE_REALITY_ENGINE:= true
HBM_SUPPORTED:= true
BYPASS_CHARGE_SUPPORTED:= true
PRODUCT_PRODUCT_PROPERTIES += ro.maintainer=@Parvez52

# ZeroOne ships its own fonts_customization.xml; drop LineageOS one to avoid duplicate install
PRODUCT_PACKAGES := $(filter-out fonts_customization.xml,$(PRODUCT_PACKAGES))
# ZeroOne bootanimation replaces LineageOS one
PRODUCT_PACKAGES := $(filter-out bootanimation.zip bootanimation-dark.zip,$(PRODUCT_PACKAGES))
