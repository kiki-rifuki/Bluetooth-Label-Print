import 'dart:typed_data';

import 'package:flutter/services.dart';

class PrinterOption {
  const PrinterOption({required this.name, required this.address});

  final String name;
  final String address;
}

class PrinterService {
  static const _channel = MethodChannel('com.kiki.labelprint.app/printer');

  static Future<bool> requestPermission() async {
    try {
      return await _channel.invokeMethod<bool>('requestBluetoothPermission') ?? false;
    } catch (_) {
      return false;
    }
  }

  static Future<List<PrinterOption>> pairedPrinters() async {
    final raw = await _channel.invokeMethod<List<dynamic>>('pairedPrinters') ?? const [];
    return raw.whereType<Map>().map((item) {
      return PrinterOption(
        name: (item['name'] as String? ?? '').trim(),
        address: item['address'] as String? ?? '',
      );
    }).where((option) => option.address.isNotEmpty).toList();
  }

  static Future<void> connect(String address) async {
    await _channel.invokeMethod<bool>('connect', {'address': address});
  }

  static Future<void> send(String address, Uint8List bytes) async {
    await _channel.invokeMethod<bool>('send', {
      'address': address,
      'bytes': bytes,
    });
  }

  static Future<PrinterOption?> loadPrinter() async {
    try {
      final raw = await _channel.invokeMethod<dynamic>('loadPrinter');
      if (raw is! Map) return null;
      final address = raw['address'] as String? ?? '';
      if (address.isEmpty) return null;
      return PrinterOption(
        name: raw['name'] as String? ?? '',
        address: address,
      );
    } catch (_) {
      return null;
    }
  }

  static Future<void> savePrinter(PrinterOption option) async {
    await _channel.invokeMethod<bool>('savePrinter', {
      'name': option.name,
      'address': option.address,
    });
  }
}

String printerErrorMessage(Object error) {
  if (error is PlatformException) {
    final message = error.message?.trim();
    if (message != null && message.isNotEmpty) return message;
  }
  return 'Bluetooth gagal';
}
