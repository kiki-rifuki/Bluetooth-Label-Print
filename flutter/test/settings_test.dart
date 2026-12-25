import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/data/pdf_file.dart';
import 'package:labelprint/data/printer_settings.dart';

void main() {
  test('validasi setelan membatasi nilai ke rentang aman', () {
    final valid = const PrinterSettings(
      labelWidthMm: 200,
      labelHeightMm: 5,
      gapMm: 99,
      density: 20,
      speed: 0,
      gridCols: 0,
      gridRows: 11,
      cropMarginMm: 51,
      cropTopMm: -2,
      skipEmpty: false,
      autoCrop: true,
      threshold: 300,
      rotation: 100,
      offsetXDots: 500,
      offsetYDots: -500,
    ).validated();

    expect(valid.labelWidthMm, 104);
    expect(valid.labelHeightMm, 10);
    expect(valid.gapMm, 10);
    expect(valid.density, 15);
    expect(valid.speed, 1);
    expect(valid.gridCols, 1);
    expect(valid.gridRows, 10);
    expect(valid.cropMarginMm, 50);
    expect(valid.cropTopMm, 0);
    expect(valid.skipEmpty, isFalse);
    expect(valid.autoCrop, isTrue);
    expect(valid.threshold, 255);
    expect(valid.rotation, 90);
    expect(valid.offsetXDots, 200);
    expect(valid.offsetYDots, -200);
  });

  test('peta setelan bolak balik mempertahankan semua field', () {
    const original = PrinterSettings(
      labelWidthMm: 80,
      labelHeightMm: 120,
      gapMm: 2,
      density: 10,
      speed: 5,
      printerName: 'XP-D4601B',
      printerAddress: 'AA:BB:CC',
      gridCols: 2,
      gridRows: 3,
      cropMarginMm: 1,
      cropSpacingMm: 2,
      cropTopMm: 3,
      cropBottomMm: 4,
      cropLeftMm: 5,
      cropRightMm: 6,
      skipEmpty: false,
      autoCrop: true,
      bitmapMode: BitmapMode.threshold,
      threshold: 200,
      invert: true,
      rotation: 180,
      scaleMode: ScaleMode.fill,
      offsetXDots: -8,
      offsetYDots: 16,
    );

    final loaded = PrinterSettings.fromMap(original.toMap());
    expect(loaded.toMap(), original.toMap());
  });

  test('jumlah label mengikuti halaman, salinan, dan sel', () {
    const files = [
      PdfFileItem(id: 1, uri: 'a', name: 'a', pageCount: 2, copies: 3),
      PdfFileItem(id: 2, uri: 'b', name: 'b', pageCount: 1, copies: 1),
    ];

    expect(labelCount(files, const PrinterSettings()), 7);
    expect(
      labelCount(files, const PrinterSettings(gridCols: 3)),
      21,
    );
    expect(
      labelCount(files, const PrinterSettings(gridCols: 3, autoCrop: true)),
      7,
    );
    expect(files.first.copyWith(copies: 2).copies, 2);
  });
}
