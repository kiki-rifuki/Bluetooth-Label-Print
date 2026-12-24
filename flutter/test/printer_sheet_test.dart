import 'package:flutter_test/flutter_test.dart';
import 'package:labelprint/printer/printer_service.dart';
import 'package:labelprint/printer/printer_sheet.dart';
import 'package:labelprint/theme.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('memilih printer memanggil connect lalu menutup sheet', (tester) async {
    String? result;
    await tester.pumpWidget(
      MaterialApp(
        theme: buildAppTheme(),
        home: Scaffold(
          body: Builder(
            builder: (context) => GestureDetector(
              onTap: () async {
                result = await showPrinterPicker(
                  context,
                  printers: const [
                    PrinterOption(name: 'XP-D4601B', address: 'AA:BB:CC'),
                  ],
                  saved: null,
                  onConnect: (option) async => 'Printer tersambung ${option.name}',
                  onTestPrint: () async => 'Test print terkirim',
                );
              },
              child: const Text('OPEN'),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('OPEN'));
    await tester.pumpAndSettle();
    expect(find.text('Pilih printer'), findsOneWidget);
    expect(find.text('XP-D4601B'), findsOneWidget);
    expect(find.text('TEST PRINT'), findsNothing);

    await tester.tap(find.text('XP-D4601B'));
    await tester.pumpAndSettle();
    expect(result, 'Printer tersambung XP-D4601B');
    expect(find.text('Pilih printer'), findsNothing);
  });

  testWidgets('tombol test print memanggil callback', (tester) async {
    String? result;
    await tester.pumpWidget(
      MaterialApp(
        theme: buildAppTheme(),
        home: Scaffold(
          body: Builder(
            builder: (context) => GestureDetector(
              onTap: () async {
                result = await showPrinterPicker(
                  context,
                  printers: const [],
                  saved: const PrinterOption(name: 'XP', address: 'AA:BB'),
                  onConnect: (option) async => 'Printer tersambung',
                  onTestPrint: () async => 'Test print terkirim',
                );
              },
              child: const Text('OPEN'),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('OPEN'));
    await tester.pumpAndSettle();
    expect(find.text('TEST PRINT'), findsOneWidget);
    await tester.tap(find.text('TEST PRINT'));
    await tester.pumpAndSettle();
    expect(result, 'Test print terkirim');
  });
}
