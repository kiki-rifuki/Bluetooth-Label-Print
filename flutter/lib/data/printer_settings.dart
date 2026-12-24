class PrinterSettings {
  const PrinterSettings({
    this.labelWidthMm = 100,
    this.labelHeightMm = 150,
    this.gapMm = 3,
    this.density = 8,
    this.speed = 4,
    this.printerName = '',
    this.printerAddress = '',
  });

  final int labelWidthMm;
  final int labelHeightMm;
  final int gapMm;
  final int density;
  final int speed;
  final String printerName;
  final String printerAddress;

  static const dotsPerMm = 8;
  static const minWidthMm = 10;
  static const maxWidthMm = 104;
  static const minHeightMm = 10;
  static const maxHeightMm = 300;

  int get labelWidthDots => labelWidthMm * dotsPerMm;
  int get labelHeightDots => labelHeightMm * dotsPerMm;

  PrinterSettings copyWith({
    int? labelWidthMm,
    int? labelHeightMm,
    int? gapMm,
    int? density,
    int? speed,
    String? printerName,
    String? printerAddress,
  }) {
    return PrinterSettings(
      labelWidthMm: labelWidthMm ?? this.labelWidthMm,
      labelHeightMm: labelHeightMm ?? this.labelHeightMm,
      gapMm: gapMm ?? this.gapMm,
      density: density ?? this.density,
      speed: speed ?? this.speed,
      printerName: printerName ?? this.printerName,
      printerAddress: printerAddress ?? this.printerAddress,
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
    );
  }
}

int _clamp(int value, int min, int max) {
  if (value < min) return min;
  if (value > max) return max;
  return value;
}
