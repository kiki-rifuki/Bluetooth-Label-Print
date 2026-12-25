import 'printer_settings.dart';

class PdfFileItem {
  const PdfFileItem({
    required this.id,
    required this.uri,
    required this.name,
    required this.pageCount,
    this.copies = 1,
  });

  final int id;
  final String uri;
  final String name;
  final int pageCount;
  final int copies;

  PdfFileItem copyWith({int? copies}) {
    return PdfFileItem(
      id: id,
      uri: uri,
      name: name,
      pageCount: pageCount,
      copies: copies ?? this.copies,
    );
  }

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'uri': uri,
      'name': name,
      'pageCount': pageCount,
      'copies': copies,
    };
  }
}

int labelCount(List<PdfFileItem> files, PrinterSettings settings) {
  return files.fold<int>(
        0,
        (sum, file) => sum + file.pageCount * file.copies,
      ) *
      settings.cellCount;
}
