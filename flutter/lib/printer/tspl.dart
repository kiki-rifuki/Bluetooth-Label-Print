import 'dart:convert';
import 'dart:typed_data';

import '../data/printer_settings.dart';

class Tspl {
  static String header(PrinterSettings settings) {
    return 'SIZE ${settings.labelWidthMm} mm,${settings.labelHeightMm} mm\r\n'
        'GAP ${settings.gapMm} mm,0 mm\r\n'
        'DIRECTION 0\r\n'
        'DENSITY ${settings.density}\r\n'
        'SPEED ${settings.speed}\r\n';
  }

  static Uint8List label(
    int widthDots,
    int heightDots,
    Uint8List data,
    int copies,
  ) {
    final prefix = ascii.encode(
      'CLS\r\nBITMAP 0,0,${(widthDots + 7) ~/ 8},$heightDots,0,',
    );
    final suffix = ascii.encode('\r\nPRINT 1,$copies\r\n');
    final out = Uint8List(prefix.length + data.length + suffix.length);
    out.setAll(0, prefix);
    out.setAll(prefix.length, data);
    out.setAll(prefix.length + data.length, suffix);
    return out;
  }
}
