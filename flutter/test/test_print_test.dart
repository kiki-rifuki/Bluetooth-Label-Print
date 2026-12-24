import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/data/printer_settings.dart';
import 'package:labelprint/printer/test_print.dart';

void main() {
  test('pola test print memakai bit 0 hitam dan bit 1 putih', () {
    final data = testLabelData(80, 80);
    final rowBytes = 10;
    expect(data.length, rowBytes * 80);

    bool white(int x, int y) {
      final byte = data[y * rowBytes + x ~/ 8];
      return (byte & (0x80 >> (x & 7))) != 0;
    }

    expect(white(16, 16), isFalse);
    expect(white(30, 25), isTrue);
  });

  test('job test print berisi header lalu satu label', () {
    final job = testPrintJob(const PrinterSettings(labelWidthMm: 100, labelHeightMm: 150));
    final text = latin1.decode(job, allowInvalid: true);
    expect(text.startsWith('SIZE 100 mm,150 mm\r\n'), isTrue);
    expect(text.contains('\r\nCLS\r\nBITMAP 0,0,100,1200,0,'), isTrue);
    expect(text.endsWith('\r\nPRINT 1,1\r\n'), isTrue);
    expect(job.length, greaterThan(120000));
  });
}
