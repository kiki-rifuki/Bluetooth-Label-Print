import 'package:flutter/services.dart';

import '../data/pdf_file.dart';
import '../data/printer_settings.dart';

class PickedPdf {
  const PickedPdf({
    required this.uri,
    required this.name,
    required this.pageCount,
  });

  final String uri;
  final String name;
  final int pageCount;
}

class PickPdfResult {
  const PickPdfResult({required this.files, required this.failed});

  final List<PickedPdf> files;
  final int failed;
}

class PdfService {
  static const _channel = MethodChannel('com.kiki.labelprint.app/pdf');

  static Future<PickPdfResult> pickPdfs() async {
    final raw = await _channel.invokeMethod<dynamic>('pickPdfs');
    if (raw is! Map) return const PickPdfResult(files: [], failed: 0);
    final list = raw['files'];
    final files = <PickedPdf>[];
    if (list is List) {
      for (final item in list) {
        if (item is! Map) continue;
        final uri = item['uri'] as String? ?? '';
        if (uri.isEmpty) continue;
        files.add(
          PickedPdf(
            uri: uri,
            name: (item['name'] as String? ?? '').trim().isEmpty
                ? uri
                : (item['name'] as String).trim(),
            pageCount: (item['pageCount'] as num?)?.toInt() ?? 0,
          ),
        );
      }
    }
    final failed = (raw['failed'] as num?)?.toInt() ?? 0;
    return PickPdfResult(files: files, failed: failed);
  }

  static Future<Uint8List?> renderPreview({
    required String uri,
    required PrinterSettings settings,
    bool original = false,
  }) async {
    try {
      return await _channel.invokeMethod<Uint8List>('renderPreview', {
        'uri': uri,
        'settings': settings.toMap(),
        'original': original,
      });
    } catch (_) {
      return null;
    }
  }

  static Future<int> countLabels({
    required List<PdfFileItem> files,
    required PrinterSettings settings,
  }) async {
    final total = await _channel.invokeMethod<int>('countLabels', {
      'files': files.map((file) => file.toMap()).toList(),
      'settings': settings.toMap(),
    });
    return total ?? 0;
  }

  static Future<int> printBatch({
    required List<PdfFileItem> files,
    required PrinterSettings settings,
  }) async {
    final sent = await _channel.invokeMethod<int>('printBatch', {
      'files': files.map((file) => file.toMap()).toList(),
      'settings': settings.toMap(),
    });
    return sent ?? 0;
  }

  static Future<PrinterSettings?> loadSettings() async {
    try {
      final raw = await _channel.invokeMethod<dynamic>('loadSettings');
      if (raw is! Map) return null;
      return PrinterSettings.fromMap(raw);
    } catch (_) {
      return null;
    }
  }

  static Future<void> saveSettings(PrinterSettings settings) async {
    await _channel.invokeMethod<bool>('saveSettings', {
      'settings': settings.toMap(),
    });
  }
}

String pdfErrorMessage(Object error, [String fallback = 'Gagal memproses PDF']) {
  if (error is PlatformException) {
    final message = error.message?.trim();
    if (message != null && message.isNotEmpty) return message;
  }
  return fallback;
}
