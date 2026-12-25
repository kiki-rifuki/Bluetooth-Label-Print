enum BitmapMode { threshold, dither }

enum ScaleMode { fit, fill }

class PrinterSettings {
  const PrinterSettings({
    this.labelWidthMm = 100,
    this.labelHeightMm = 150,
    this.gapMm = 3,
    this.density = 8,
    this.speed = 4,
    this.printerName = '',
    this.printerAddress = '',
    this.gridCols = 1,
    this.gridRows = 1,
    this.cropMarginMm = 0,
    this.cropSpacingMm = 0,
    this.cropTopMm = 0,
    this.cropBottomMm = 0,
    this.cropLeftMm = 0,
    this.cropRightMm = 0,
    this.skipEmpty = true,
    this.autoCrop = false,
    this.bitmapMode = BitmapMode.dither,
    this.threshold = 128,
    this.invert = false,
    this.rotation = 0,
    this.scaleMode = ScaleMode.fit,
    this.offsetXDots = 0,
    this.offsetYDots = 0,
  });

  final int labelWidthMm;
  final int labelHeightMm;
  final int gapMm;
  final int density;
  final int speed;
  final String printerName;
  final String printerAddress;
  final int gridCols;
  final int gridRows;
  final int cropMarginMm;
  final int cropSpacingMm;
  final int cropTopMm;
  final int cropBottomMm;
  final int cropLeftMm;
  final int cropRightMm;
  final bool skipEmpty;
  final bool autoCrop;
  final BitmapMode bitmapMode;
  final int threshold;
  final bool invert;
  final int rotation;
  final ScaleMode scaleMode;
  final int offsetXDots;
  final int offsetYDots;

  static const dotsPerMm = 8;
  static const minWidthMm = 10;
  static const maxWidthMm = 104;
  static const minHeightMm = 10;
  static const maxHeightMm = 300;
  static const maxGrid = 10;
  static const maxCropMm = 50;
  static const maxOffsetDots = 200;
  static const maxCopies = 99;

  int get labelWidthDots => labelWidthMm * dotsPerMm;
  int get labelHeightDots => labelHeightMm * dotsPerMm;
  int get cellCount => autoCrop ? 1 : gridCols * gridRows;

  String get cacheKey => [
        labelWidthMm,
        labelHeightMm,
        gapMm,
        density,
        speed,
        gridCols,
        gridRows,
        cropMarginMm,
        cropSpacingMm,
        cropTopMm,
        cropBottomMm,
        cropLeftMm,
        cropRightMm,
        skipEmpty,
        autoCrop,
        bitmapMode.name,
        threshold,
        invert,
        rotation,
        scaleMode.name,
        offsetXDots,
        offsetYDots,
      ].join('|');

  PrinterSettings copyWith({
    int? labelWidthMm,
    int? labelHeightMm,
    int? gapMm,
    int? density,
    int? speed,
    String? printerName,
    String? printerAddress,
    int? gridCols,
    int? gridRows,
    int? cropMarginMm,
    int? cropSpacingMm,
    int? cropTopMm,
    int? cropBottomMm,
    int? cropLeftMm,
    int? cropRightMm,
    bool? skipEmpty,
    bool? autoCrop,
    BitmapMode? bitmapMode,
    int? threshold,
    bool? invert,
    int? rotation,
    ScaleMode? scaleMode,
    int? offsetXDots,
    int? offsetYDots,
  }) {
    return PrinterSettings(
      labelWidthMm: labelWidthMm ?? this.labelWidthMm,
      labelHeightMm: labelHeightMm ?? this.labelHeightMm,
      gapMm: gapMm ?? this.gapMm,
      density: density ?? this.density,
      speed: speed ?? this.speed,
      printerName: printerName ?? this.printerName,
      printerAddress: printerAddress ?? this.printerAddress,
      gridCols: gridCols ?? this.gridCols,
      gridRows: gridRows ?? this.gridRows,
      cropMarginMm: cropMarginMm ?? this.cropMarginMm,
      cropSpacingMm: cropSpacingMm ?? this.cropSpacingMm,
      cropTopMm: cropTopMm ?? this.cropTopMm,
      cropBottomMm: cropBottomMm ?? this.cropBottomMm,
      cropLeftMm: cropLeftMm ?? this.cropLeftMm,
      cropRightMm: cropRightMm ?? this.cropRightMm,
      skipEmpty: skipEmpty ?? this.skipEmpty,
      autoCrop: autoCrop ?? this.autoCrop,
      bitmapMode: bitmapMode ?? this.bitmapMode,
      threshold: threshold ?? this.threshold,
      invert: invert ?? this.invert,
      rotation: rotation ?? this.rotation,
      scaleMode: scaleMode ?? this.scaleMode,
      offsetXDots: offsetXDots ?? this.offsetXDots,
      offsetYDots: offsetYDots ?? this.offsetYDots,
    );
  }

  PrinterSettings validated() {
    return PrinterSettings(
      labelWidthMm: _clamp(labelWidthMm, minWidthMm, maxWidthMm),
      labelHeightMm: _clamp(labelHeightMm, minHeightMm, maxHeightMm),
      gapMm: _clamp(gapMm, 0, 10),
      density: _clamp(density, 0, 15),
      speed: _clamp(speed, 1, 6),
      printerName: printerName,
      printerAddress: printerAddress,
      gridCols: _clamp(gridCols, 1, maxGrid),
      gridRows: _clamp(gridRows, 1, maxGrid),
      cropMarginMm: _clamp(cropMarginMm, 0, maxCropMm),
      cropSpacingMm: _clamp(cropSpacingMm, 0, maxCropMm),
      cropTopMm: _clamp(cropTopMm, 0, maxCropMm),
      cropBottomMm: _clamp(cropBottomMm, 0, maxCropMm),
      cropLeftMm: _clamp(cropLeftMm, 0, maxCropMm),
      cropRightMm: _clamp(cropRightMm, 0, maxCropMm),
      skipEmpty: skipEmpty,
      autoCrop: autoCrop,
      bitmapMode: bitmapMode,
      threshold: _clamp(threshold, 0, 255),
      invert: invert,
      rotation: _nearestRotation(rotation),
      scaleMode: scaleMode,
      offsetXDots: _clamp(offsetXDots, -maxOffsetDots, maxOffsetDots),
      offsetYDots: _clamp(offsetYDots, -maxOffsetDots, maxOffsetDots),
    );
  }

  Map<String, dynamic> toMap() {
    return {
      'labelWidthMm': labelWidthMm,
      'labelHeightMm': labelHeightMm,
      'gapMm': gapMm,
      'density': density,
      'speed': speed,
      'printerName': printerName,
      'printerAddress': printerAddress,
      'gridCols': gridCols,
      'gridRows': gridRows,
      'cropMarginMm': cropMarginMm,
      'cropSpacingMm': cropSpacingMm,
      'cropTopMm': cropTopMm,
      'cropBottomMm': cropBottomMm,
      'cropLeftMm': cropLeftMm,
      'cropRightMm': cropRightMm,
      'skipEmpty': skipEmpty,
      'autoCrop': autoCrop,
      'bitmapMode': bitmapMode.name,
      'threshold': threshold,
      'invert': invert,
      'rotation': rotation,
      'scaleMode': scaleMode.name,
      'offsetXDots': offsetXDots,
      'offsetYDots': offsetYDots,
    };
  }

  factory PrinterSettings.fromMap(Map<dynamic, dynamic> map) {
    const d = PrinterSettings();
    int readInt(String key, int fallback) {
      final value = map[key];
      return value is num ? value.toInt() : fallback;
    }

    bool readBool(String key, bool fallback) {
      final value = map[key];
      return value is bool ? value : fallback;
    }

    BitmapMode readBitmapMode() {
      return switch (map['bitmapMode']) {
        'threshold' => BitmapMode.threshold,
        'dither' => BitmapMode.dither,
        _ => d.bitmapMode,
      };
    }

    ScaleMode readScaleMode() {
      return switch (map['scaleMode']) {
        'fill' => ScaleMode.fill,
        'fit' => ScaleMode.fit,
        _ => d.scaleMode,
      };
    }

    return PrinterSettings(
      labelWidthMm: readInt('labelWidthMm', d.labelWidthMm),
      labelHeightMm: readInt('labelHeightMm', d.labelHeightMm),
      gapMm: readInt('gapMm', d.gapMm),
      density: readInt('density', d.density),
      speed: readInt('speed', d.speed),
      printerName: map['printerName'] as String? ?? d.printerName,
      printerAddress: map['printerAddress'] as String? ?? d.printerAddress,
      gridCols: readInt('gridCols', d.gridCols),
      gridRows: readInt('gridRows', d.gridRows),
      cropMarginMm: readInt('cropMarginMm', d.cropMarginMm),
      cropSpacingMm: readInt('cropSpacingMm', d.cropSpacingMm),
      cropTopMm: readInt('cropTopMm', d.cropTopMm),
      cropBottomMm: readInt('cropBottomMm', d.cropBottomMm),
      cropLeftMm: readInt('cropLeftMm', d.cropLeftMm),
      cropRightMm: readInt('cropRightMm', d.cropRightMm),
      skipEmpty: readBool('skipEmpty', d.skipEmpty),
      autoCrop: readBool('autoCrop', d.autoCrop),
      bitmapMode: readBitmapMode(),
      threshold: readInt('threshold', d.threshold),
      invert: readBool('invert', d.invert),
      rotation: readInt('rotation', d.rotation),
      scaleMode: readScaleMode(),
      offsetXDots: readInt('offsetXDots', d.offsetXDots),
      offsetYDots: readInt('offsetYDots', d.offsetYDots),
    ).validated();
  }
}

int _clamp(int value, int min, int max) {
  if (value < min) return min;
  if (value > max) return max;
  return value;
}

int _nearestRotation(int value) {
  const rotations = [0, 90, 180, 270];
  var best = rotations.first;
  var bestDiff = (best - value).abs();
  for (final rotation in rotations.skip(1)) {
    final diff = (rotation - value).abs();
    if (diff < bestDiff) {
      best = rotation;
      bestDiff = diff;
    }
  }
  return best;
}
