#!/bin/bash
set -e
cd ~/lunaris
git clone --depth 1 --filter=blob:none --sparse https://android.googlesource.com/platform/prebuilts/clang/host/linux-x86 ~/clang-new
cd ~/clang-new && git sparse-checkout set clang-r639965
cp -r clang-r639965 ~/lunaris/prebuilts/clang/host/linux-x86/
~/lunaris/prebuilts/clang/host/linux-x86/clang-r639965/bin/clang --version
git clone --depth 1 https://github.com/andrey167/LunarisRu.git ~/ru-new
cp -r ~/ru-new/frameworks ~/ru-new/packages ~/lunaris/
echo Done
