import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/app.dart';
import 'package:labelprint/data/printer_settings.dart';
import 'package:material_ui/material_ui.dart';

const _pdfChannel = MethodChannel('com.kiki.labelprint.app/pdf');
const _printerChannel = MethodChannel('com.kiki.labelprint.app/printer');

void main() {
  testWidgets('home skeleton menampilkan header dan state kosong',
      (tester) async {
    await tester.pumpWidget(const LabelprintApp());
    await tester.pumpAndSettle();
    expect(find.text('LABELPRINT'), findsOneWidget);
    expect(find.text('Printer belum tersambung'), findsOneWidget);
    expect(find.text('Belum ada label'), findsOneWidget);
    expect(find.text('Tambah PDF buat mulai.'), findsOneWidget);
    expect(find.text('TAMBAH PDF'), findsOneWidget);
    expect(find.text('Label'), findsNothing);
  });

  testWidgets('tab setelan berpindah halaman dan garis indikator',
      (tester) async {
    await tester.pumpWidget(
      const MaterialApp(home: AppShell(initialPage: AppPage.label)),
    );
    await tester.pumpAndSettle();
    expect(find.text('Label'), findsOneWidget);
    expect(find.text('Potong'), findsOneWidget);
    expect(find.text('Bitmap'), findsOneWidget);
    expect(find.text('Preview PDF'), findsOneWidget);

    final indicator = find.byType(AnimatedAlign);
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(-1, 0),
    );

    await tester.tap(find.text('Potong'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(0, 0),
    );
    expect(find.text('Potong'), findsOneWidget);
    expect(find.text('Preview PDF'), findsOneWidget);

    await tester.tap(find.text('Bitmap'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<AnimatedAlign>(indicator).alignment,
      const Alignment(1, 0),
    );
    expect(find.text('Bitmap'), findsOneWidget);
    expect(find.text('Mode'), findsOneWidget);
    expect(find.text('Dither'), findsOneWidget);

    await tester.tap(find.text('←'));
    await tester.pumpAndSettle();
    expect(find.text('Belum ada label'), findsOneWidget);
  });

  testWidgets('bitmap mengganti tampilan, mode, threshold, dan invert',
      (tester) async {
    await tester.pumpWidget(
      const MaterialApp(home: AppShell(initialPage: AppPage.bitmap)),
    );
    await tester.pumpAndSettle();
    expect(find.text('Hasil'), findsOneWidget);
    expect(find.text('Dither'), findsOneWidget);
    expect(find.text('Off'), findsOneWidget);
    expect(find.text('Threshold'), findsNothing);

    await tester.tap(find.text('Tampilan'));
    await tester.pump();
    expect(find.text('Asli'), findsOneWidget);

    await tester.tap(find.text('Mode'));
    await tester.pump();
    expect(find.text('Threshold'), findsNWidgets(2));
    expect(find.text('128'), findsOneWidget);

    await tester.ensureVisible(find.text('Invert'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Invert'));
    await tester.pump();
    expect(find.text('On'), findsOneWidget);
  });

  testWidgets('printer tersimpan dianggap tersambung saat app dibuka',
      (tester) async {
    final messenger =
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
    messenger.setMockMethodCallHandler(_pdfChannel, (call) async {
      if (call.method == 'loadSettings') {
        return const PrinterSettings(
          printerName: 'XP-D4601B',
          printerAddress: 'AA:BB:CC',
        ).toMap();
      }
      return null;
    });
    messenger.setMockMethodCallHandler(_printerChannel, (call) async {
      if (call.method == 'loadPrinter') {
        return {'name': 'XP-D4601B', 'address': 'AA:BB:CC'};
      }
      return null;
    });
    addTearDown(() {
      messenger.setMockMethodCallHandler(_pdfChannel, null);
      messenger.setMockMethodCallHandler(_printerChannel, null);
    });

    await tester.pumpWidget(const LabelprintApp());
    await tester.pumpAndSettle();
    expect(find.text('Printer belum tersambung'), findsNothing);
  });

  testWidgets('tambah PDF menghitung label dan mencetak batch',
      (tester) async {
    final messenger =
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
    Map<dynamic, dynamic>? printed;
    messenger.setMockMethodCallHandler(_pdfChannel, (call) async {
      switch (call.method) {
        case 'loadSettings':
          return const PrinterSettings(
            printerName: 'XP-D4601B',
            printerAddress: 'AA:BB:CC',
          ).toMap();
        case 'pickPdfs':
          return {
            'files': [
              {'uri': 'content://label', 'name': 'Label.pdf', 'pageCount': 2},
            ],
            'failed': 0,
          };
        case 'renderPreview':
          return null;
        case 'countLabels':
          return 2;
        case 'printBatch':
          printed = call.arguments as Map;
          return 2;
      }
      return null;
    });
    messenger.setMockMethodCallHandler(_printerChannel, (call) async {
      if (call.method == 'loadPrinter') {
        return {'name': 'XP-D4601B', 'address': 'AA:BB:CC'};
      }
      return null;
    });
    addTearDown(() {
      messenger.setMockMethodCallHandler(_pdfChannel, null);
      messenger.setMockMethodCallHandler(_printerChannel, null);
    });

    await tester.pumpWidget(const LabelprintApp());
    await tester.pumpAndSettle();

    await tester.tap(find.text('TAMBAH PDF'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 600));
    await tester.pumpAndSettle();

    expect(find.text('Label lu'), findsOneWidget);
    expect(find.text('Label.pdf'), findsOneWidget);
    expect(find.text('2 halaman'), findsOneWidget);
    expect(find.text('2 label'), findsOneWidget);

    await tester.tap(find.text('PRINT'));
    await tester.pumpAndSettle();
    expect(printed, isNotNull);
    expect((printed!['settings'] as Map)['printerAddress'], 'AA:BB:CC');
    expect((printed!['files'] as List).first['copies'], 1);
    expect(find.text('Selesai. 2 label terkirim.'), findsOneWidget);

    await tester.pumpWidget(const SizedBox());
  });
}
