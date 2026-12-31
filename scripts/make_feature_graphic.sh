#!/usr/bin/env bash
#
# make_feature_graphic.sh - build the 1024x500 Play Store feature graphic.
#
# Recreates the layer geometry of etc/feature-graphic.xcf with ImageMagick.
# Canvas 1024x500. Layers, bottom to top (name, size, position):
#
#   Background         1024x500  (0,0)     gradient, extracted as background.png
#   rhymer shadow       432x531  (21,19)
#   rhymer.png          368x467  (33,31)
#   thesaurus shadow    344x499  (253,-5)
#   thesaurus.png       280x435  (265,7)
#   dictionary shadow   344x499  (461,-3)
#   dictionary.png      280x435  (473,9)
#   composer shadow     432x531  (603,19)
#   composer.png        368x467  (615,31)
#
# Each shadow is a black silhouette of its screenshot, offset (+20,+20),
# with ~32px blur half-spread. A shadow layer is its image layer +64px in
# both dimensions, positioned at (-12,-12) relative to the image layer.
#
# Usage: scripts/make_feature_graphic.sh
#
# Environment tunables:
#   MAGICK   ImageMagick command   (default: auto-detect magick, then convert)
#   SRC      screenshot folder     (default: screenshots/localhost:50875-light)
#   BG       background image      (default: background.png)
#   OUT      output image          (default: feature-graphic.png)
#   OPACITY  shadow opacity 0..1   (default: 0.6)
#   BLUR     gaussian sigma        (default: 0x10, ~30px spread; keep 3*sigma <= 32)
#   A_*      rotation angles       (defaults below)
#   KEEP=1   keep intermediate files in the temp dir (default: delete)
#
set -euo pipefail

MAGICK=${MAGICK:-}
SRC=${SRC:-screenshots/localhost:50875-light}
BG=${BG:-etc/feature-graphic-background.png}
OUT=${OUT:-feature-graphic.png}
OPACITY=${OPACITY:-0.6}
BLUR=${BLUR:-0x10}

# Rotation angles. Signs are a guess: outer screenshots tilt outward,
# inner ones tilt slightly the same way. If the result mirrors the XCF,
# negate all four (for example A_RHYMER=19.6 A_COMPOSER=-19.6).
A_RHYMER=${A_RHYMER:--19.6}
A_THESAURUS=${A_THESAURUS:--4.1}
A_DICTIONARY=${A_DICTIONARY:-4.1}
A_COMPOSER=${A_COMPOSER:-19.6}

WORK=$(mktemp -d)
trap '[[ ${KEEP:-0} == 1 ]] || rm -rf "$WORK"' EXIT

fail() { echo "error: $*" >&2; exit 1; }

# Pick the ImageMagick command. IM7 provides magick, IM6 provides convert.
# Set MAGICK explicitly to override the detection.
if [[ -z $MAGICK ]]; then
  if command -v magick >/dev/null 2>&1; then
    MAGICK=magick
  elif command -v convert >/dev/null 2>&1 \
    && convert -version 2>/dev/null | grep -qi imagemagick; then
    MAGICK=convert
  else
    fail "ImageMagick not found - install it, or set MAGICK to its command"
  fi
fi
command -v "$MAGICK" >/dev/null 2>&1 || fail "ImageMagick not found: $MAGICK"
[[ -f $BG  ]] || fail "missing $BG - extract the gradient from etc/feature-graphic.xcf first"
[[ -d $SRC ]] || fail "missing screenshot folder: $SRC"

# build <name> <resize> <angle> <expected rotated size>
build() {
  local n=$1 size=$2 ang=$3 expect=$4 w h got

  # Rotate on a transparent background. +repage keeps the tight bbox.
  "$MAGICK" "$SRC/$n.png" -resize "$size!" -alpha set \
    -background none -rotate "$ang" +repage "$WORK/rot_$n.png"

  # The \n matters: without a trailing newline, read returns status 1
  # and set -e would exit the script here.
  read -r w h < <("$MAGICK" "$WORK/rot_$n.png" -format '%w %h\n' info:)
  got=${w}x${h}
  [[ $got == "$expect" ]] \
    || echo "warning: $n rotated to $got, XCF layer is $expect - tune resize or angle" >&2

  # Shadow: 32px transparent border (holds the blur), black RGB,
  # blurred alpha scaled by OPACITY. The silhouette sits at +32+32 in
  # the padded canvas. Compositing this canvas at (image pos -12)
  # puts the silhouette at image pos +20, matching the XCF.
  "$MAGICK" "$WORK/rot_$n.png" -bordercolor none -border 32 \
    -channel RGB -evaluate set 0 +channel \
    -blur "$BLUR" \
    -channel A -evaluate multiply "$OPACITY" +channel \
    "$WORK/shadow_$n.png"
}

build rhymer     245x408 "$A_RHYMER"     368x467
build thesaurus  251x418 "$A_THESAURUS"  280x435
build dictionary 251x418 "$A_DICTIONARY" 280x435
build composer   245x408 "$A_COMPOSER"   368x467

# Assemble bottom-to-top at the XCF layer positions.
"$MAGICK" "$BG" \
  "$WORK/shadow_rhymer.png"     -geometry +21+19   -composite \
  "$WORK/rot_rhymer.png"        -geometry +33+31   -composite \
  "$WORK/shadow_thesaurus.png"  -geometry +253-5   -composite \
  "$WORK/rot_thesaurus.png"     -geometry +265+7   -composite \
  "$WORK/shadow_dictionary.png" -geometry +461-3   -composite \
  "$WORK/rot_dictionary.png"    -geometry +473+9   -composite \
  "$WORK/shadow_composer.png"   -geometry +603+19  -composite \
  "$WORK/rot_composer.png"      -geometry +615+31  -composite \
  "$OUT"

echo "wrote $OUT"
