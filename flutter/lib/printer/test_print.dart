import 'dart:convert';
import 'dart:math' as math;
import 'dart:typed_data';

import '../data/printer_settings.dart';
import 'tspl.dart';

Uint8List testLabelData(int width, int height) {
  final rowBytes = (width + 7) ~/ 8;
  final data = Uint8List(rowBytes * height)..fillRange(0, rowBytes * height, 0xFF);

  void black(int x, int y) {
    if (x < 0 || y < 0 || x >= width || y >= height) return;
    final index = y * rowBytes + x ~/ 8;
    data[index] = data[index] & (0xFF ^ (0x80 >> (x & 7)));
  }

  void rect(int left, int top, int right, int bottom) {
    for (var y = top; y < bottom; y++) {
      for (var x = left; x < right; x++) {
        black(x, y);
      }
    }
  }

  void line(int x0, int y0, int x1, int y1) {
    final steps = math.max((x1 - x0).abs(), (y1 - y0).abs());
    for (var i = 0; i <= steps; i++) {
      final x = x0 + (x1 - x0) * i ~/ steps;
      final y = y0 + (y1 - y0) * i ~/ steps;
      rect(x - 1, y - 1, x + 2, y + 2);
    }
  }

  const margin = 16;
  const border = 4;
  rect(margin, margin, width - margin, margin + border);
  rect(margin, height - margin - border, width - margin, height - margin);
  rect(margin, margin, margin + border, height - margin);
  rect(width - margin - border, margin, width - margin, height - margin);

  final left = margin + border;
  final top = margin + border;
  final right = width - margin - border;
  final bottom = height - margin - border;
  line(left, top, right, bottom);
  line(right - 1, top, left - 1, bottom);

  final bandTop = (height - 64) ~/ 2;
  for (var y = bandTop; y < bandTop + 64; y++) {
    for (var x = left; x < right; x++) {
      if (((x - left) ~/ 16 + (y - bandTop) ~/ 16).isEven) {
        black(x, y);
      }
    }
  }
  return data;
}

Uint8List testPrintJob(PrinterSettings settings) {
  final s = settings.validated();
  final header = ascii.encode(Tspl.header(s));
  final data = testLabelData(s.labelWidthDots, s.labelHeightDots);
  final label = Tspl.label(s.labelWidthDots, s.labelHeightDots, data, 1);
  final out = Uint8List(header.length + label.length);
  out.setAll(0, header);
  out.setAll(header.length, label);
  return out;
}
