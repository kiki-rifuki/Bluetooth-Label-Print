import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/data/printer_settings.dart';
import 'package:labelprint/printer/tspl.dart';

void main() {
  const reference = PrinterSettings(
    labelWidthMm: 100,
    labelHeightMm: 150,
    gapMm: 3,
    density: 8,
    speed: 4,
  );

  test('header TSPL sama persis dengan referensi', () {
    const expected = 'SIZE 100 mm,150 mm\r\n'
        'GAP 3 mm,0 mm\r\n'
        'DIRECTION 0\r\n'
        'DENSITY 8\r\n'
        'SPEED 4\r\n';
    expect(Tspl.header(reference), expected);
  });

  test('label membungkus data bitmap dengan CLS dan PRINT', () {
    final data = Uint8List.fromList([0x33, 0xFF]);
    final expected = ascii.encode('CLS\r\nBITMAP 0,0,1,2,0,') +
        data +
        ascii.encode('\r\nPRINT 1,2\r\n');
    expect(Tspl.label(8, 2, data, 2), orderedEquals(expected));
  });

  test('lebar bitmap dibulatkan ke byte utuh', () {
    final block = latin1.decode(
      Tspl.label(100, 1200, Uint8List(13 * 1200), 1),
    );
    expect(block.startsWith('CLS\r\nBITMAP 0,0,13,1200,0,'), isTrue);
    expect(block.endsWith('\r\nPRINT 1,1\r\n'), isTrue);
  });

  test('validasi ukuran label dibatasi maksimal 104 mm', () {
    const settings = PrinterSettings(labelWidthMm: 105, density: 20);
    final valid = settings.validated();
    expect(valid.labelWidthMm, 104);
    expect(valid.labelWidthDots, 832);
    expect(valid.density, 15);
  });
}
