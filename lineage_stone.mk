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

# Inherit some common Lineage stuff.
$(call inherit-product, vendor/lineage/config/common_mini_phone.mk)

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

WITH_GMS:= false
TARGET_DISABLE_MATLOG:= true
TARGET_SUPPORTS_QUICK_TAP:= false
TARGET_ENABLE_BLUR:= true
TARGET_LOW_END_BLUR:= true
TARGET_OPTIMIZED_DEXOPT:= true
TARGET_FACE_UNLOCK_SUPPORTED:= true
TARGET_ENABLE_FP_OVERRIDE:= false
SURFACE_FLINGER_BOOST:= true
USE_REALITY_ENGINE:= true
HBM_SUPPORTED:= true
BYPASS_CHARGE_SUPPORTED:= true
LUNARIS_MAINTAINER := @Parvez52
PRODUCT_PRODUCT_PROPERTIES += ro.lunaris.maintainer=@Parvez52
